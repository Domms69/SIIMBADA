/**
 * ============================================================
 * CHATBOT SISKA — SIMBADA PANGAN
 * Floating widget chatbot yang melayani pertanyaan seputar
 * sistem informasi manajemen data pangan.
 *
 * Dipanggil dengan: SISKABOT.init()
 * ============================================================
 */
const SISKABOT = (function () {

    // ─── Konfigurasi ────────────────────────────────────────
    const CONFIG = {
        apiEndpoint: '/api/v1/chat',
        botName: 'Siska',
        greeting: 'Halo! Saya **Siska**, Asisten Ahli Ketahanan Pangan SIMBADA PANGAN. \uD83C\uDF3E\n\nAda yang bisa saya bantu? Ketik **#menu** untuk lihat daftar perintah.',
        storageKey: 'siskabot_history'
    };

    // ─── State ──────────────────────────────────────────────
    let isOpen = false;
    let isSending = false;

    // ─── DOM References (diisi oleh buildUI) ────────────────
    let els = {};

    // ─── Utility: Escape HTML ───────────────────────────────
    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    // ─── Utility: render Markdown sederhana ─────────────────
    // Support: **bold**,  \n newline
    function renderMarkdown(text) {
        return escapeHtml(text)
            .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
            .replace(/\n/g, '<br>');
    }

    // ─── Utility: Waktu sekarang ────────────────────────────
    function getTimeStr() {
        const d = new Date();
        return d.getHours().toString().padStart(2, '0') + ':' +
               d.getMinutes().toString().padStart(2, '0');
    }

    // ─── Utility: Scroll ke bawah ───────────────────────────
    function scrollDown() {
        requestAnimationFrame(() => {
            els.messages.scrollTop = els.messages.scrollHeight;
        });
    }

    // ─── Load / Save history dari sessionStorage ────────────
    function loadHistory() {
        try {
            const raw = sessionStorage.getItem(CONFIG.storageKey);
            return raw ? JSON.parse(raw) : [];
        } catch { return []; }
    }

    function saveHistory(history) {
        try {
            sessionStorage.setItem(CONFIG.storageKey, JSON.stringify(history));
        } catch { /* quota exceeded — abaikan */ }
    }

    // ─── Render bubble pesan ────────────────────────────────
    function renderBubble(text, type) {
        const cssClass = type === 'user' ? 'siskabot-user'
                       : type === 'error' ? 'siskabot-error'
                       : 'siskabot-bot';

        const div = document.createElement('div');
        div.className = 'siskabot-bubble ' + cssClass;

        // Bot & error: render markdown. User: plain.
        if (type === 'user') {
            div.textContent = text;
        } else {
            div.innerHTML = renderMarkdown(text);
        }

        // Timestamp
        const time = document.createElement('div');
        time.className = 'siskabot-time';
        time.textContent = getTimeStr();
        div.appendChild(time);

        return div;
    }

    // ─── Tampilkan 1 pesan di panel ────────────────────────
    function addMessage(text, type) {
        // Simpan ke history
        const history = loadHistory();
        history.push({ text, type, time: getTimeStr() });
        saveHistory(history);

        // Render
        const bubble = renderBubble(text, type);
        els.messages.appendChild(bubble);
        scrollDown();
    }

    // ─── Tampilkan / sembunyikan typing indicator ───────────
    function showTyping(show) {
        els.typing.style.display = show ? 'flex' : 'none';
        if (show) scrollDown();
    }

    // ─── Kirim pesan ke API ────────────────────────────────
    async function sendMessage(text) {
        if (isSending || !text.trim()) return;
        isSending = true;
        els.sendBtn.disabled = true;

        // Tampilkan pesan user
        addMessage(text.trim(), 'user');
        els.input.value = '';
        els.input.style.height = 'auto';

        // Typing indicator
        showTyping(true);

        try {
            // Dapatkan token auth
            const token = localStorage.getItem('token')
                       || localStorage.getItem('authToken')
                       || sessionStorage.getItem('authToken')
                       || '';

            const headers = {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            };
            if (token) headers['Authorization'] = 'Bearer ' + token;

            const resp = await fetch(CONFIG.apiEndpoint, {
                method: 'POST',
                headers: headers,
                body: JSON.stringify({ message: text.trim() })
            });

            // Coba parse JSON
            let json;
            try {
                json = await resp.json();
            } catch (parseError) {
                json = null;
            }

            // Tangani response sukses
            if (resp.ok && json && json.status === 'success' && json.data) {
                showTyping(false);
                addMessage(json.data.reply, json.data.type || 'bot');
                isSending = false;
                els.sendBtn.disabled = false;
                els.input.focus();
                return;
            }

            // Buat pesan error berdasarkan status HTTP
            let errorMessage;
            if (resp.status === 401) {
                errorMessage = 'Sesi login Anda telah habis atau Anda belum login. Silakan login terlebih dahulu untuk menggunakan fitur chat.\n\n' +
                               '🔗 <a href="/login.html" style="color:#4ade80;text-decoration:underline;">Klik di sini untuk login</a>';
            } else if (resp.status === 403) {
                errorMessage = 'Anda tidak memiliki izin untuk mengakses fitur ini. Hubungi administrator.';
            } else if (resp.status === 404) {
                errorMessage = 'Endpoint chat tidak ditemukan. Pastikan server berjalan dengan benar dan endpoint /api/v1/chat tersedia.';
            } else if (resp.status >= 500) {
                errorMessage = 'Terjadi kesalahan pada server. Silakan coba lagi nanti.';
            } else {
                errorMessage = 'Maaf, terjadi kesalahan saat memproses pesan. Silakan coba lagi.';
            }

            // Perkaya dengan message dari JSON response jika ada
            if (json && json.message) {
                errorMessage += '\n\nDetail: ' + json.message;
            } else if (resp.statusText) {
                errorMessage += '\n\nDetail: ' + resp.statusText;
            }

            showTyping(false);
            addMessage(errorMessage, 'error');
        } catch (err) {
            showTyping(false);
            addMessage(
                'Tidak dapat terhubung ke server. Pastikan aplikasi berjalan di port 8081.\n\n' +
                'Detail: ' + (err.message || 'Network error'),
                'error'
            );
        }

        isSending = false;
        els.sendBtn.disabled = false;
        els.input.focus();
    }

    // ─── Bangun UI widget ──────────────────────────────────
    function buildUI() {
        // Cegah duplikasi
        if (document.getElementById('siskabot-fab')) return;

        // ── FAB Button ──
        const fab = document.createElement('button');
        fab.id = 'siskabot-fab';
        fab.setAttribute('aria-label', 'Buka Chatbot Siska');
        fab.innerHTML = `
            <svg viewBox="0 0 24 24">
                <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
            </svg>
            <span id="siskabot-badge"></span>
        `;

        // ── Chat Panel ──
        const panel = document.createElement('div');
        panel.id = 'siskabot-panel';

        // Header
        panel.innerHTML = `
            <div id="siskabot-header">
                <img id="siskabot-header-avatar" src="/images/siska-avatar.png" alt="Siska">
                <div id="siskabot-header-info">
                    <div id="siskabot-header-name">Siska</div>
                    <div id="siskabot-header-status">Asisten Ketahanan Pangan</div>
                </div>
                <button id="siskabot-close" aria-label="Tutup">
                    <svg viewBox="0 0 24 24">
                        <line x1="18" y1="6" x2="6" y2="18"/>
                        <line x1="6" y1="6" x2="18" y2="18"/>
                    </svg>
                </button>
            </div>
            <div id="siskabot-messages"></div>
            <div id="siskabot-typing">
                <span></span><span></span><span></span>
            </div>
            <div id="siskabot-input-area">
                <textarea id="siskabot-input" rows="1" placeholder="Ketik pesan..."></textarea>
                <button id="siskabot-send" aria-label="Kirim">
                    <svg viewBox="0 0 24 24">
                        <line x1="22" y1="2" x2="11" y2="13"/>
                        <polygon points="22 2 15 22 11 13 2 9 22 2"/>
                    </svg>
                </button>
            </div>
        `;

        document.body.appendChild(fab);
        document.body.appendChild(panel);

        // Simpan referensi
        els = {
            fab: fab,
            panel: panel,
            messages: panel.querySelector('#siskabot-messages'),
            typing: panel.querySelector('#siskabot-typing'),
            input: panel.querySelector('#siskabot-input'),
            sendBtn: panel.querySelector('#siskabot-send'),
            closeBtn: panel.querySelector('#siskabot-close'),
            badge: fab.querySelector('#siskabot-badge')
        };
    }

    // ─── Event Bindings ─────────────────────────────────────
    function bindEvents() {
        // Buka / Tutup panel
        els.fab.addEventListener('click', togglePanel);
        els.closeBtn.addEventListener('click', closePanel);

        // Kirim via tombol
        els.sendBtn.addEventListener('click', () => {
            sendMessage(els.input.value);
        });

        // Kirim via Enter (Shift+Enter = newline)
        els.input.addEventListener('keydown', (e) => {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                sendMessage(els.input.value);
            }
        });

        // Auto-resize textarea
        els.input.addEventListener('input', () => {
            els.input.style.height = 'auto';
            els.input.style.height = Math.min(els.input.scrollHeight, 120) + 'px';
        });

        // Tutup panel dengan Escape
        document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape' && isOpen) closePanel();
        });
    }

    // ─── Buka Panel ─────────────────────────────────────────
    function openPanel() {
        isOpen = true;
        els.panel.style.display = 'flex';
        els.badge.style.display = 'none';

        // Jika belum ada pesan, load history atau sapa
        if (els.messages.children.length === 0) {
            const history = loadHistory();
            if (history.length > 0) {
                // Restore history
                history.forEach(item => {
                    const bubble = renderBubble(item.text, item.type);
                    els.messages.appendChild(bubble);
                });
                scrollDown();
            } else {
                // Sapaan pertama
                addMessage(CONFIG.greeting, 'bot');
            }
        }

        // Fokus input
        setTimeout(() => els.input.focus(), 300);
    }

    // ─── Tutup Panel ────────────────────────────────────────
    function closePanel() {
        isOpen = false;
        els.panel.style.display = 'none';
    }

    // ─── Toggle Panel ───────────────────────────────────────
    function togglePanel() {
        if (isOpen) {
            closePanel();
        } else {
            openPanel();
        }
    }

    // ─── Public API ─────────────────────────────────────────
    return {
        /**
         * Inisialisasi chatbot: bangun UI + bind events.
         * Panggil sekali setelah DOM siap.
         */
        init: function () {
            if (document.readyState === 'loading') {
                document.addEventListener('DOMContentLoaded', () => {
                    buildUI();
                    bindEvents();
                });
            } else {
                buildUI();
                bindEvents();
            }
        },

        /**
         * Buka panel chatbot secara programatis.
         */
        open: function () {
            if (!isOpen) openPanel();
        },

        /**
         * Tutup panel chatbot.
         */
        close: function () {
            if (isOpen) closePanel();
        }
    };
})();

// Auto-init jika halaman ingin langsung mengaktifkan
// Cukup panggil SISKABOT.init() di halaman masing-masing
