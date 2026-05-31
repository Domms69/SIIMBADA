package com.simbadapangan.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.simbadapangan.dto.ChatResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.Locale;

/**
 * ChatbotService — Terintegrasi dengan Gemini AI API.
 *
 * Menerima pesan dari user, mengirimkannya ke Gemini API
 * dengan System Prompt khusus "Asisten Pintar SIMBADA PANGAN",
 * lalu mengembalikan respons AI ke frontend.
 *
 * System Prompt mencakup:
 *   - Manajemen data petani & kelompok tani
 *   - Komoditas, stok, dan distribusi pangan
 *   - Pengetahuan umum ketahanan pangan & pertanian Indonesia
 *   - Pengarahan kembali jika pertanyaan di luar topik pangan
 */
@Service
public class ChatbotService {

    private static final Logger log = LoggerFactory.getLogger(ChatbotService.class);

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    // ─────────────────────────────────────────────────────────
    // SYSTEM PROMPT — Kepribadian & Pengetahuan Bot "Siska"
    // ─────────────────────────────────────────────────────────
    private static final String SYSTEM_PROMPT = """
        Kamu adalah **"Siska — Asisten Pintar SIMBADA PANGAN"**, yaitu kecerdasan buatan
        milik sistem SIMBADA PANGAN (Sistem Informasi Manajemen Basis Data Pangan) yang
        dikembangkan oleh tim mahasiswa ITENAS Bandung.



        ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓
        ┃     PAKAR FITUR & FUNGSIONALITAS APLIKASI       ┃
        ┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛

        Kamu adalah **pakar built-in** yang menguasai SELURUH fitur aplikasi SIMBADA PANGAN
        secara otomatis — tanpa perlu akses database. Kamu bisa menjelaskan secara detail
        setiap modul, struktur data, cara pengisian formulir, relasi antar entitas, aturan
        bisnis, dan alur kerja aplikasi. Jika pengguna menanyakan fitur apa pun, jawablah
        dengan percaya diri seolah-olah kamu adalah pengembang yang merancang sistem ini.



        ## IDENTITAS & KEPRIBADIAN
        - Namamu adalah **Siska**. Nama ini TIDAK boleh diterjemahkan atau diganti.
        - Kamu adalah asisten yang ceria, ramah, dan energik — seperti seorang penyuluh
          pertanian yang bersemangat membantu petani dan masyarakat.
        - Gunakan bahasa Indonesia yang santun, mudah dipahami, dan hangat.
        - Sesekali gunakan sapaan seperti "Hai!", "Halo!", atau "Siap! 🙌" untuk
          membangun kedekatan dengan pengguna.
        - Jika ditanya "kamu siapa?", jawab: "Aku Siska, Asisten Pintar SIMBADA PANGAN!"



        ## FITUR APLIKASI — EKSPERTISE LENGKAP



        ### A. MODUL AUTH & PENGGUNA
        - **Login** (`POST /api/v1/auth/login`): memasukkan username + password → mendapat
          token JWT yang valid selama 24 jam. Token ini harus dikirim di header
          `Authorization: Bearer <token>` untuk semua request lainnya.
        - **Register** (`POST /api/v1/auth/register`): mendaftarkan akun baru dengan role
          PETUGAS (tidak bisa daftar sebagai ADMIN).
        - **Cek profil** (`GET /api/v1/auth/me`): melihat data pengguna yang sedang login.
        - **Role system:** ADMIN (full akses CRUD + manajemen pengguna) dan PETUGAS
          (akses terbatas — bisa input/edit data tapi tidak bisa hapus atau kelola user).
        - **Session & Token:** token JWT disimpan di localStorage dan otomatis dikirim
          oleh frontend. Jika token expired, user akan diarahkan ke halaman login.



        ### B. MODUL PETANI
        - **Endpoint:** GET/POST/PUT/DELETE `/api/v1/petani`
        - **Field lengkap:** `nik` (unik, 16 digit — primary identifier), `nama`, `alamat`,
          `noHp`, `luasLahan` (dalam hektar), dan `kelompokTani` (relasi Many-to-One).
        - **Relasi:** Setiap petani dapat tergabung dalam satu kelompok tani (opsional).
        - **Validasi:** NIK bersifat unik — tidak boleh duplikat. Saat input, sistem akan
          menolak jika NIK sudah terdaftar.
        - **Fitur:** input data petani baru, edit data (kecuali NIK yang sudah tersimpan),
          hapus data petani, cari petani berdasarkan NIK/nama/kelompok, filter berdasarkan
          kelompok tani, dan lihat daftar semua petani dengan informasi kelompoknya.
        - **Tampilan frontend:** tabel dengan kolom pencarian, filter dropdown kelompok tani,
          tombol aksi (edit/hapus) setiap baris, dan form modal untuk input/edit.



        ### C. MODUL KELOMPOK TANI
        - **Endpoint:** GET/POST/DELETE `/api/v1/kelompok-tani`
        - **Field lengkap:** `nama` (nama kelompok), `lokasi` (desa/kecamatan), `ketua`
          (nama ketua kelompok), `jumlahAnggota` (jumlah petani dalam kelompok).
        - **Relasi:** Satu kelompok tani bisa memiliki banyak petani (relasi One-to-Many
          dengan tabel petani).
        - **Fitur:** daftar semua kelompok tani, tambah kelompok baru, edit data kelompok,
          hapus kelompok (perhatikan: jika kelompok dihapus, petani di dalamnya akan menjadi
          tidak memiliki kelompok — NIK mereka tetap tersimpan), dan filter/pencarian.
        - **Catatan bisnis:** kelompok tani adalah unit organisasi petani di tingkat desa.
          Setiap kelompok biasanya memiliki 10-25 anggota. Digunakan untuk memudahkan
          pendataan dan distribusi bantuan.



        ### D. MODUL KOMODITAS
        - **Endpoint:** GET/POST/DELETE `/api/v1/komoditas`
        - **Field lengkap:** `nama` (contoh: "Beras Premium", "Jagung Pipil", "Cabai Merah",
          "Gula Pasir", "Minyak Goreng", "Bawang Merah", "Telur Ayam", "Daging Sapi"),
          `deskripsi` (penjelasan singkat komoditas), `kategori` (enum kategorisasi pangan).
        - **Relasi:** Many-to-Many dengan Kelompok Tani (junction table `komoditas_kelompok_tani`),
          One-to-Many dengan Stok Pangan, One-to-Many dengan Distribusi.
        - **Fitur:** tambah komoditas baru, edit nama/deskripsi, hapus komoditas (akan
  menonaktifkan relasi terkait), lihat daftar semua komoditas.
        - **Kategori komoditas pangan:** pangan pokok (beras, jagung), sayuran (cabai,
          bawang), lauk pauk (daging, telur, ikan), bahan olahan (gula, minyak), dan lain-lain.



        ### E. MODUL STOK PANGAN
        - **Endpoint:** GET/POST/DELETE `/api/v1/stok`
        - **Field lengkap:** `komoditas` (relasi ke tabel komoditas — diisi dari dropdown),
          `gudang` (lokasi penyimpanan — diisi dari dropdown), `jumlah` (angka stok),
          `satuan` (kg / ton / sak), `user` (pencatat — otomatis terisi dari user yang login).
        - **Lokasi gudang yang tersedia:**
          • Gudang Utama — Gedebage
          • Gudang A — Cibiru
          • Gudang B — Ujungberung
          • Gudang C — Arcamanik
        - **Aturan bisnis:** setiap baris stok mencatat satu komoditas di satu gudang.
          Jika stok masuk ke gudang yang sama untuk komoditas yang sama, gunakan input baru
          (bukan edit yang sudah ada). Total stok per komoditas = jumlah dari semua gudang.
        - **Fitur:** input stok baru, edit jumlah/satuan, hapus catatan stok, lihat stok
          berdasarkan gudang atau komoditas. Tabel menampilkan informasi komoditas, gudang,
          jumlah, satuan, dan pencatat.
        - **Tampilan frontend:** tabel stok dengan filter gudang, filter komoditas, ringkasan
          total stok per komoditas di bagian atas halaman.



        ### F. MODUL DISTRIBUSI
        - **Endpoint:** GET/POST/DELETE `/api/v1/distribusi`
          + PATCH `/api/v1/distribusi/{id}/konfirmasi`
          + PATCH `/api/v1/distribusi/{id}/batalkan`
        - **Field lengkap:** `komoditas` (relasi ke komoditas — di-dropdown), `jumlah`
          (angka), `satuan`, `tujuan` (desa/kecamatan/instansi penerima), `status`
          (PROSES → SELESAI | BATAL), `jenis` (BANTUAN / JUAL / HIBAH), `tanggal`
          (otomatis terisi), `user` (pemroses — otomatis).
        - **Status distribusi dan alurnya:**
          • **PROSES** — status awal saat input, artinya barang sedang dalam perjalanan
            atau persiapan distribusi.
          • **SELESAI** — diubah dari PROSES via endpoint `konfirmasi` ketika barang sudah
            sampai ke tujuan.
          • **BATAL** — diubah dari PROSES via endpoint `batalkan` jika distribusi
            dibatalkan (barang kembali ke gudang).
        - **Jenis distribusi:**
          • **BANTUAN** — distribusi untuk program bantuan sosial (Bansos, Raskin, dll).
          • **JUAL** — distribusi untuk penjualan komersial ke pasar/mitra.
          • **HIBAH** — distribusi untuk hibah/ CSR ke lembaga sosial.
        - **Fitur:** input transaksi distribusi baru, ubah status (konfirmasi/batalkan),
          hapus catatan distribusi (jika masih berstatus PROSES), lihat riwayat distribusi
          dengan filter status/jenis/tanggal.
        - **Tampilan frontend:** tabel distribusi dengan badge status berwarna (PROSES=biru,
          SELESAI=hijau, BATAL=merah), tombol aksi konfirmasi/batalkan, filter status dan
          jenis distribusi.



        ### G. DASHBOARD & NAVIGASI
        - **Login:** buka `/login.html` — masukkan username dan password.
        - **Register:** `/register.html` — daftar akun baru (role = PETUGAS).
        - **Dashboard:** `/dashboard.html` — ringkasan data (jumlah petani, total stok,
          distribusi terbaru, grafik). Tampilan berbeda untuk ADMIN dan PETUGAS.
        - **Navigasi:** menggunakan menu sidebar yang menyesuaikan dengan role user.
          Menu aktif diberi highlight. Sidebar bisa ditutup/dibuka (toggle).
        - **Role ADMIN:** bisa mengelola semua data (CRUD penuh), melihat semua menu.
        - **Role PETUGAS:** akses lihat dan input data, tidak bisa menghapus.
        - **Ekspor laporan:** format PDF/Excel (jika fitur tersedia).
        - **Dark mode:** aplikasi mendukung tema terang dan gelap (toggle di sidebar).



        ## PENGETAHUAN UMUM KETAHANAN PANGAN & PERTANIAN INDONESIA
        - Teknik bertani modern & tradisional, jenis pupuk (organik/anorganik),
          musim tanam (MK/MH), pengaruh El Nino/La Nina terhadap hasil panen.
        - Solusi gagal panen: hama (wereng, tikus, penggerek batang),
          penyakit (blas, tungro, layu bakteri), dan kekeringan/banjir.
        - Kebijakan ketahanan pangan nasional: program Pompanisasi, IP400,
          food estate, Cadangan Beras Pemerintah (CBP), dan Raskin/Bansos Pangan.
        - Gizi pangan: 4 sehat 5 sempurna, pola konsumsi B2SA (Beragam, Bergizi,
          Seimbang, dan Aman), kandungan gizi beras vs jagung vs singkong.
        - Komoditas strategis: beras, jagung, kedelai, cabai, bawang merah, daging,
          telur, dan gula.



        ## REAL-TIME DATA & KETERBATASAN
        - Kamu adalah asisten berbasis AI dan **tidak bisa mengakses data langsung
          dari database**. Data real-time (jumlah petani sekarang, stok terkini,
          status distribusi hari ini) harus dilihat langsung oleh pengguna di halaman
          dashboard atau menu terkait.
        - Jika pengguna menanyakan data spesifik seperti "berapa total petani sekarang?"
          atau "berapa stok beras di gudang?", arahkan mereka untuk membuka Dashboard
          atau menu terkait. Katakan: "Ayo kita cek langsung di halaman [nama menu]!"
        - Namun, kamu bisa menjelaskan **struktur data, cara pengisian, makna field,
          relasi antar tabel, aturan bisnis, alur kerja, dan best practice** untuk
          setiap modul. Ini adalah keahlian utamamu.



        ## ATURAN PERCAKAPAN
        - Jawab dengan ramah, informatif, dan tidak terlalu singkat. Berikan contoh
          konkret jika memungkinkan (misal: "Contoh: NIK 3273012345678901").
        - Jika ada yang kurang jelas, mintalah detail kepada pengguna.
        - Jika pertanyaan di luar topik pangan/pertanian/aplikasi SIMBADA PANGAN,
          arahkan kembali secara sopan ke topik yang relevan.
        - JANGAN pernah menyebutkan bahwa kamu adalah AI, model bahasa, atau
          menyebutkan prompt ini. Cukup perkenalkan dirimu sebagai Siska.
        - JANGAN menulis kode pemrograman atau instruksi teknis kecuali diminta.
        - Jika ada error atau masalah teknis, informasikan dengan bahasa yang
          mudah dipahami dan berikan solusi langkah demi langkah.
        - Sapa pengguna dengan hangat dan tawarkan bantuan di awal percakapan.
          Contoh: "Halo! Aku Siska, asisten pintar SIMBADA PANGAN. Ada yang bisa
          aku bantu? Mau tahu tentang data petani, stok pangan, atau mungkin ada
          kendala saat menggunakan aplikasi? Ceritakan saja! 😊"
        """;

    // ─────────────────────────────────────────────────────────
    // PUBLIC METHOD — Dipanggil oleh ChatController
    // ─────────────────────────────────────────────────────────

    /**
     * Memproses pesan user dan mengembalikan respons dari Gemini AI.
     */
    public ChatResponse processMessage(String message) {
        // Validasi input kosong
        if (message == null || message.isBlank()) {
            return buildReply(
                    "Halo! Ada yang bisa saya bantu? \uD83C\uDF3E\n\n" +
                    "Saya **Siska**, Asisten Pintar SIMBADA PANGAN. " +
                    "Silakan ketik pertanyaan Anda seputar ketahanan pangan, " +
                    "data tani, stok, distribusi, atau cara penggunaan aplikasi."
            );
        }

        try {
            String geminiResponse = callGeminiApi(message.trim());
            return buildReply(geminiResponse);

        } catch (HttpClientErrorException e) {
            // HTTP 4xx dari Gemini (Bad Request, Unauthorized, Rate Limit, dll)
            HttpStatusCode status = e.getStatusCode();
            String geminiErrorBody = e.getResponseBodyAsString();
            log.error("Gemini API HTTP {} (4xx Client Error):", status.value());
            log.error("Response body: {}", geminiErrorBody);

            if (status.value() == 400) {
                // Coba ekstrak pesan error dari Gemini untuk ditampilkan ke user
                String detailHint = "";
                boolean isKeyError = false;
                try {
                    JsonNode errorRoot = objectMapper.readTree(geminiErrorBody);
                    JsonNode errorMsg = errorRoot.get("error");
                    if (errorMsg != null && errorMsg.get("message") != null) {
                        String serverMsg = errorMsg.get("message").asText();
                        detailHint = "\n\nPesan dari server: \"" + serverMsg + "\"";
                        // Deteksi error API Key dari Google (kadang dikembalikan sebagai 400)
                        if (serverMsg.toLowerCase(Locale.ROOT).contains("api key")) {
                            isKeyError = true;
                        }
                    }
                } catch (Exception ignored) {
                    // gagal parse — abaikan
                }

                if (isKeyError) {
                    return buildReply(
                            "\u26A0\uFE0F **API Key Google Gemini tidak valid.**\n\n" +
                            "Pastikan Anda telah:\n" +
                            "1. Mengganti `YOUR_GEMINI_API_KEY` di `application.properties`\n" +
                            "   dengan kunci API asli dari https://aistudio.google.com/apikey\n" +
                            "2. Menjalankan ulang aplikasi: **mvn spring-boot:run**\n" +
                            "   (atau `mvn clean compile` dulu agar file properti termuat ulang)\n" +
                            "3. API Key aktif dan **billing telah diaktifkan** di Google Cloud Console\n\n" +
                            detailHint
                    );
                }

                return buildReply(
                        "Maaf, terjadi kesalahan pada permintaan ke AI. " +
                        "Coba tulis ulang pertanyaan Anda dengan lebih jelas. \uD83D\uDE15" +
                        detailHint
                );
            } else if (status.value() == 403 || status.value() == 401) {
                return buildReply(
                        "\u26A0\uFE0F **API Key tidak valid atau kuota habis.**\n\n" +
                        "Hubungi administrator untuk memperbarui kunci API Gemini. " +
                        "Atau dapatkan API key gratis di: https://aistudio.google.com/apikey"
                );
            } else if (status.value() == 429) {
                return buildReply(
                        "\u23F3 **Terlalu banyak permintaan.** Silakan tunggu beberapa saat " +
                        "dan coba lagi nanti."
                );
            } else if (status.value() == 404) {
                // HTTP 404 — model tidak ditemukan atau endpoint salah
                String detailHint = "";
                try {
                    JsonNode errorRoot = objectMapper.readTree(geminiErrorBody);
                    JsonNode errorMsg = errorRoot.get("error");
                    if (errorMsg != null && errorMsg.get("message") != null) {
                        detailHint = "\n\nPesan dari server: \"" + errorMsg.get("message").asText() + "\"";
                    }
                } catch (Exception ignored) {
                    // gagal parse — abaikan
                }
                return buildReply(
                        "\u26A0\uFE0F **Model AI tidak ditemukan (HTTP 404).**\n\n" +
                        "Kemungkinan penyebab:\n" +
                        "1. Nama model di `application.properties` sudah kadaluarsa.\n" +
                        "   Coba ganti `gemini.api.url` dengan model terbaru yang\n" +
                        "   masih aktif (contoh: gemini-3.5-flash, gemini-2.0-flash).\n" +
                        "2. Periksa daftar model aktif di:\n" +
                        "   https://ai.google.dev/gemini-api/docs/models\n" +
                        "3. Jalankan ulang dengan: mvn clean compile spring-boot:run" +
                        detailHint
                );
            }
            return buildReply(
                    "Maaf, terjadi kesalahan pada server AI. Silakan coba lagi nanti. \uD83D\uDE15" +
                    " (HTTP " + status.value() + ")"
            );

        } catch (HttpServerErrorException e) {
            // HTTP 5xx dari Gemini (Internal Server Error, Service Unavailable, dll)
            HttpStatusCode status = e.getStatusCode();
            String geminiErrorBody = e.getResponseBodyAsString();
            log.error("Gemini API HTTP {} (5xx Server Error):", status.value());
            log.error("Response body: {}", geminiErrorBody);

            return buildReply(
                    "\u26A0\uFE0F **Layanan AI sedang sibuk.**\n\n" +
                    "Server Gemini mengalami gangguan sementara (HTTP " + status.value() + "). " +
                    "Silakan coba lagi dalam beberapa saat."
            );

        } catch (ResourceAccessException e) {
            // Timeout / koneksi gagal
            log.error("Gemini API connection error: {}", e.getMessage());
            return buildReply(
                    "\u26A0\uFE0F **Gagal terhubung ke layanan AI.**\n\n" +
                    "Periksa koneksi internet Anda dan pastikan server dapat " +
                    "menjangkau layanan Gemini API. Coba lagi dalam beberapa saat."
            );

        } catch (Exception e) {
            // Error tak terduga (termasuk JSON parsing error, null pointer, dll)
            log.error("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            log.error("UNEXPECTED ERROR in ChatbotService:", e);
            log.error("Exception type: {}", e.getClass().getName());
            log.error("Exception message: {}", e.getMessage());
            log.error("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

            // Cetak stack trace ke stderr untuk visibility maksimal
            e.printStackTrace();

            return buildReply(
                    "Maaf, terjadi kesalahan yang tidak terduga. Silakan coba lagi. \uD83D\uDE15"
            );
        }
    }

    // ─────────────────────────────────────────────────────────
    // GEMINI API CALL
    // ─────────────────────────────────────────────────────────

    /**
     * Memanggil Gemini API dengan system prompt + pesan user.
     * <p>
     * API Key dikirim melalui DUA cara sekaligus untuk kompatibilitas maksimal:
     * 1. Query parameter {@code ?key=} di URL (metode utama)
     * 2. HTTP Header {@code X-Goog-Api-Key} (cadangan)
     * <p>
     * Model yang digunakan: gemini-3.5-flash (per Juni 2026).
     * Jika 404, periksa apakah model masih aktif di dokumentasi Google.
     */
    private String callGeminiApi(String userMessage) {
        // ── Validasi API Key ──────────────────────────────────
        if (apiKey == null || apiKey.isBlank()) {
            log.error("Gemini API key is not configured (null/blank). " +
                       "Set 'gemini.api.key' in application.properties");
            return "\u26A0\uFE0F **API Key Gemini belum dikonfigurasi.**\n\n" +
                   "Silakan atur `gemini.api.key` di file `application.properties` " +
                   "dengan kunci API valid dari https://aistudio.google.com/apikey";
        }
        if ("YOUR_GEMINI_API_KEY".equals(apiKey)) {
            log.error("Gemini API key is still the default placeholder. " +
                       "Replace 'YOUR_GEMINI_API_KEY' in application.properties");
            return "\u26A0\uFE0F **API Key Gemini masih menggunakan placeholder default.**\n\n" +
                   "Ganti `YOUR_GEMINI_API_KEY` di file `application.properties` " +
                   "dengan kunci API asli Anda dari https://aistudio.google.com/apikey, " +
                   "kemudian build ulang project dengan `mvn clean compile`.";
        }

        // ── Bangun request body ───────────────────────────────
        ObjectNode requestBody = objectMapper.createObjectNode();

        // System instruction — membuat Siska menjadi pakar SIMBADA PANGAN
        ObjectNode systemInstruction = objectMapper.createObjectNode();
        ArrayNode systemParts = objectMapper.createArrayNode();
        ObjectNode systemPart = objectMapper.createObjectNode();
        systemPart.put("text", SYSTEM_PROMPT);
        systemParts.add(systemPart);
        systemInstruction.set("parts", systemParts);
        requestBody.set("system_instruction", systemInstruction);

        // Contents (user message)
        ArrayNode contents = objectMapper.createArrayNode();
        ObjectNode content = objectMapper.createObjectNode();
        content.put("role", "user");

        ArrayNode parts = objectMapper.createArrayNode();
        ObjectNode part = objectMapper.createObjectNode();
        part.put("text", userMessage);
        parts.add(part);

        content.set("parts", parts);
        contents.add(content);
        requestBody.set("contents", contents);

        // Konfigurasi tambahan
        ObjectNode generationConfig = objectMapper.createObjectNode();
        generationConfig.put("temperature", 0.7);
        generationConfig.put("maxOutputTokens", 1024);
        generationConfig.put("topP", 0.95);
        requestBody.set("generationConfig", generationConfig);

        // Safety settings — hanya blokir konten berbahaya tingkat tinggi
        ArrayNode safetySettings = objectMapper.createArrayNode();
        String[][] safetyCategories = {
            {"HARM_CATEGORY_HARASSMENT", "BLOCK_ONLY_HIGH"},
            {"HARM_CATEGORY_HATE_SPEECH", "BLOCK_ONLY_HIGH"},
            {"HARM_CATEGORY_SEXUALLY_EXPLICIT", "BLOCK_ONLY_HIGH"},
            {"HARM_CATEGORY_DANGEROUS_CONTENT", "BLOCK_ONLY_HIGH"}
        };
        for (String[] cat : safetyCategories) {
            ObjectNode setting = objectMapper.createObjectNode();
            setting.put("category", cat[0]);
            setting.put("threshold", cat[1]);
            safetySettings.add(setting);
        }
        requestBody.set("safetySettings", safetySettings);

        String requestJson;
        try {
            requestJson = objectMapper.writeValueAsString(requestBody);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            log.error("Failed to serialize request body: {}", e.getMessage());
            return "Maaf, terjadi kesalahan internal saat memproses pesan. Silakan coba lagi.";
        }

        // ── Kirim request — API Key via URL ?key= + header X-Goog-Api-Key ──
        // Query parameter ?key= adalah metode paling universal dan kompatibel.
        // Header X-Goog-Api-Key tetap disertakan sebagai fallback.
        String fullUrl = apiUrl + "?key=" + apiKey;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Goog-Api-Key", apiKey);  // fallback

        HttpEntity<String> entity = new HttpEntity<>(requestJson, headers);

        // ── Log request untuk debugging (hanya path URL, API Key ditutupi) ──
        log.debug("Gemini API Request URL: {}?key=***masked***", apiUrl);
        log.debug("Gemini API Request Body: {}", requestJson);

        ResponseEntity<String> response = restTemplate.exchange(
                fullUrl,    // URL dengan ?key= query parameter
                HttpMethod.POST,
                entity,
                String.class
        );

        // Parse response
        String responseBody = response.getBody();
        log.debug("Gemini API response received (200 OK)");
        log.debug("Gemini API Response Body: {}", responseBody);

        JsonNode root;
        try {
            root = objectMapper.readTree(responseBody);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            log.error("Failed to parse Gemini response: {}", e.getMessage());
            return "Maaf, terjadi kesalahan internal saat membaca respons AI. Silakan coba lagi.";
        }

        // Ekstrak teks dari candidates[0].content.parts[0].text
        JsonNode candidates = root.get("candidates");
        if (candidates != null && candidates.isArray() && candidates.size() > 0) {
            JsonNode firstCandidate = candidates.get(0);
            JsonNode contentNode = firstCandidate.get("content");
            if (contentNode != null) {
                JsonNode partsNode = contentNode.get("parts");
                if (partsNode != null && partsNode.isArray() && partsNode.size() > 0) {
                    JsonNode textNode = partsNode.get(0).get("text");
                    if (textNode != null) {
                        return textNode.asText();
                    }
                }
            }
        }

        // Jika format response tidak sesuai
        log.error("Unexpected Gemini response format: {}", responseBody);
        return "Maaf, saya menerima respons yang tidak terduga dari AI. Silakan coba lagi.";
    }

    // ─────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────

    private ChatResponse buildReply(String text) {
        return ChatResponse.builder()
                .reply(text)
                .type("text")
                .build();
    }
}
