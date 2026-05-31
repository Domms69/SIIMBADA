package com.simbadapangan.service.impl;

import com.simbadapangan.dto.StokPanganRequest;
import com.simbadapangan.dto.StokPanganResponse;
import com.simbadapangan.model.entity.Komoditas;
import com.simbadapangan.model.entity.StokPangan;
import com.simbadapangan.model.entity.User;
import com.simbadapangan.repository.KomoditasRepository;
import com.simbadapangan.repository.StokPanganRepository;
import com.simbadapangan.repository.UserRepository;
import com.simbadapangan.service.StokPanganService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation StokPanganService - Menerapkan Polymorphism dengan @Override
 * Layanan untuk mengelola data Stok Pangan
 */
@Service
@RequiredArgsConstructor
@Transactional
public class StokPanganServiceImpl implements StokPanganService {

    private final StokPanganRepository stokPanganRepository;
    private final KomoditasRepository komoditasRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<StokPanganResponse> findAll() {
        return stokPanganRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public StokPanganResponse findById(Long id) {
        StokPangan stok = stokPanganRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Stok Pangan tidak ditemukan dengan ID: " + id));
        return mapToResponse(stok);
    }

    @Override
    public StokPanganResponse save(StokPanganRequest request) {
        Komoditas komoditas = komoditasRepository.findById(request.getKomoditasId())
                .orElseThrow(() -> new EntityNotFoundException("Komoditas tidak ditemukan"));

        User updatedBy = null;
        if (request.getUpdatedBy() != null) {
            updatedBy = userRepository.findById(request.getUpdatedBy())
                    .orElseThrow(() -> new EntityNotFoundException("User tidak ditemukan"));
        }

        StokPangan stok = StokPangan.builder()
                .komoditas(komoditas)
                .jumlahStok(request.getJumlahStok())
                .lokasiGudang(request.getLokasiGudang())
                .tanggalUpdate(request.getTanggalUpdate())
                .keterangan(request.getKeterangan())
                .updatedBy(updatedBy)
                .build();

        StokPangan saved = stokPanganRepository.save(stok);
        return mapToResponse(saved);
    }

    @Override
    public StokPanganResponse update(Long id, StokPanganRequest request) {
        StokPangan stok = stokPanganRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Stok Pangan tidak ditemukan dengan ID: " + id));

        if (!stok.getKomoditas().getId().equals(request.getKomoditasId())) {
            Komoditas komoditas = komoditasRepository.findById(request.getKomoditasId())
                    .orElseThrow(() -> new EntityNotFoundException("Komoditas tidak ditemukan"));
            stok.setKomoditas(komoditas);
        }

        stok.setJumlahStok(request.getJumlahStok());
        stok.setLokasiGudang(request.getLokasiGudang());
        stok.setTanggalUpdate(request.getTanggalUpdate());
        stok.setKeterangan(request.getKeterangan());

        if (request.getUpdatedBy() != null) {
            User updatedBy = userRepository.findById(request.getUpdatedBy())
                    .orElseThrow(() -> new EntityNotFoundException("User tidak ditemukan"));
            stok.setUpdatedBy(updatedBy);
        }

        StokPangan updated = stokPanganRepository.save(stok);
        return mapToResponse(updated);
    }

    @Override
    public void deleteById(Long id) {
        if (!stokPanganRepository.existsById(id)) {
            throw new EntityNotFoundException("Stok Pangan tidak ditemukan dengan ID: " + id);
        }
        stokPanganRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StokPanganResponse> findByKomoditas(Long komoditasId) {
        return stokPanganRepository.findByKomoditasId(komoditasId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalStok(Long komoditasId) {
        return stokPanganRepository.getTotalStokByKomoditasId(komoditasId);
    }

    private StokPanganResponse mapToResponse(StokPangan stok) {
        return StokPanganResponse.builder()
                .id(stok.getId())
                .komoditasId(stok.getKomoditas().getId())
                .namaKomoditas(stok.getKomoditas().getNamaKomoditas())
                .jumlahStok(stok.getJumlahStok())
                .lokasiGudang(stok.getLokasiGudang())
                .tanggalUpdate(stok.getTanggalUpdate())
                .keterangan(stok.getKeterangan())
                .updatedBy(stok.getUpdatedBy() != null ? stok.getUpdatedBy().getNamaLengkap() : null)
                .createdAt(stok.getCreatedAt())
                .build();
    }

}
