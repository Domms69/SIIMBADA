package com.simbadapangan.service.impl;

import com.simbadapangan.dto.BatalDistribusiRequest;
import com.simbadapangan.dto.DistribusiRequest;
import com.simbadapangan.dto.DistribusiResponse;
import com.simbadapangan.model.entity.Distribusi;
import com.simbadapangan.model.entity.Komoditas;
import com.simbadapangan.model.entity.User;
import com.simbadapangan.model.enums.StatusDistribusi;
import com.simbadapangan.repository.DistribusiRepository;
import com.simbadapangan.repository.KomoditasRepository;
import com.simbadapangan.repository.UserRepository;
import com.simbadapangan.service.DistribusiService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation DistribusiService - Menerapkan Polymorphism dengan @Override
 * Method konfirmasi() dan batalkan() = Polymorphism runtime
 * Layanan untuk mengelola data Distribusi
 */
@Service
@RequiredArgsConstructor
@Transactional
public class DistribusiServiceImpl implements DistribusiService {

    private final DistribusiRepository distribusiRepository;
    private final KomoditasRepository komoditasRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<DistribusiResponse> findAll() {
        return distribusiRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DistribusiResponse findById(Long id) {
        Distribusi distribusi = distribusiRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Distribusi tidak ditemukan dengan ID: " + id));
        return mapToResponse(distribusi);
    }

    @Override
    public DistribusiResponse update(Long id, DistribusiRequest request) {
        Distribusi distribusi = distribusiRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Distribusi tidak ditemukan dengan ID: " + id));

        // Hanya distribusi dengan status PROSES yang bisa diedit
        if (distribusi.getStatus() != StatusDistribusi.PROSES) {
            throw new IllegalStateException("Hanya distribusi dengan status PROSES yang dapat diedit");
        }

        Komoditas komoditas = komoditasRepository.findById(request.getKomoditasId())
                .orElseThrow(() -> new EntityNotFoundException("Komoditas tidak ditemukan"));

        User petugas = null;
        if (request.getPetugasId() != null) {
            petugas = userRepository.findById(request.getPetugasId())
                    .orElseThrow(() -> new EntityNotFoundException("Petugas tidak ditemukan"));
        }

        distribusi.setKomoditas(komoditas);
        distribusi.setJumlah(request.getJumlah());
        distribusi.setTanggalDistribusi(request.getTanggalDistribusi());
        distribusi.setTujuan(request.getTujuan());
        distribusi.setJenisDistribusi(request.getJenisDistribusi());
        distribusi.setPetugas(petugas);
        distribusi.setCatatan(request.getCatatan());

        Distribusi updated = distribusiRepository.save(distribusi);
        return mapToResponse(updated);
    }

    @Override
    public DistribusiResponse create(DistribusiRequest request) {
        Komoditas komoditas = komoditasRepository.findById(request.getKomoditasId())
                .orElseThrow(() -> new EntityNotFoundException("Komoditas tidak ditemukan"));

        User petugas = null;
        if (request.getPetugasId() != null) {
            petugas = userRepository.findById(request.getPetugasId())
                    .orElseThrow(() -> new EntityNotFoundException("Petugas tidak ditemukan"));
        }

        Distribusi distribusi = Distribusi.builder()
                .komoditas(komoditas)
                .jumlah(request.getJumlah())
                .tanggalDistribusi(request.getTanggalDistribusi())
                .tujuan(request.getTujuan())
                .jenisDistribusi(request.getJenisDistribusi())
                .petugas(petugas)
                .catatan(request.getCatatan())
                .status(StatusDistribusi.PROSES)
                .build();

        Distribusi saved = distribusiRepository.save(distribusi);
        return mapToResponse(saved);
    }

    /**
     * Polymorphism - Method untuk mengkonfirmasi distribusi selesai
     */
    @Override
    public DistribusiResponse konfirmasi(Long id) {
        Distribusi distribusi = distribusiRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Distribusi tidak ditemukan dengan ID: " + id));

        if (distribusi.getStatus() == StatusDistribusi.BATAL) {
            throw new IllegalStateException("Distribusi sudah dibatalkan, tidak dapat dikonfirmasi");
        }

        // Polymorphism: Memanggil method konfirmasi() pada entity
        distribusi.konfirmasi();

        Distribusi updated = distribusiRepository.save(distribusi);
        return mapToResponse(updated);
    }

    /**
     * Polymorphism - Method untuk membatalkan distribusi
     */
    @Override
    public DistribusiResponse batalkan(Long id, BatalDistribusiRequest request) {
        Distribusi distribusi = distribusiRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Distribusi tidak ditemukan dengan ID: " + id));

        if (distribusi.getStatus() == StatusDistribusi.SELESAI) {
            throw new IllegalStateException("Distribusi sudah selesai, tidak dapat dibatalkan");
        }

        // Polymorphism: Memanggil method batalkan() pada entity
        distribusi.batalkan(request.getAlasanBatal());

        Distribusi updated = distribusiRepository.save(distribusi);
        return mapToResponse(updated);
    }

    @Override
    public void deleteById(Long id) {
        Distribusi distribusi = distribusiRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Distribusi tidak ditemukan dengan ID: " + id));

        // Hanya distribusi dengan status BATAL yang bisa dihapus
        if (distribusi.getStatus() != StatusDistribusi.BATAL) {
            throw new IllegalStateException("Hanya distribusi dengan status BATAL yang dapat dihapus");
        }

        distribusiRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DistribusiResponse> findByStatus(StatusDistribusi status) {
        return distribusiRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private DistribusiResponse mapToResponse(Distribusi distribusi) {
        return DistribusiResponse.builder()
                .id(distribusi.getId())
                .komoditasId(distribusi.getKomoditas().getId())
                .namaKomoditas(distribusi.getKomoditas().getNamaKomoditas())
                .jumlah(distribusi.getJumlah())
                .tanggalDistribusi(distribusi.getTanggalDistribusi())
                .tujuan(distribusi.getTujuan())
                .jenisDistribusi(distribusi.getJenisDistribusi())
                .petugasId(distribusi.getPetugas() != null ? distribusi.getPetugas().getId() : null)
                .namaPetugas(distribusi.getPetugas() != null ? distribusi.getPetugas().getNamaLengkap() : null)
                .status(distribusi.getStatus())
                .catatan(distribusi.getCatatan())
                .createdAt(distribusi.getCreatedAt())
                .build();
    }

}
