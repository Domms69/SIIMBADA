package com.simbadapangan.service.impl;

import com.simbadapangan.dto.KomoditasRequest;
import com.simbadapangan.dto.KomoditasResponse;
import com.simbadapangan.model.entity.Komoditas;
import com.simbadapangan.model.enums.KategoriEnum;
import com.simbadapangan.repository.KomoditasRepository;
import com.simbadapangan.service.KomoditasService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation KomoditasService - Menerapkan Polymorphism dengan @Override
 * Layanan untuk mengelola data Komoditas
 */
@Service
@RequiredArgsConstructor
@Transactional
public class KomoditasServiceImpl implements KomoditasService {

    private final KomoditasRepository komoditasRepository;

    @Override
    @Transactional(readOnly = true)
    public List<KomoditasResponse> findAll() {
        return komoditasRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public KomoditasResponse findById(Long id) {
        Komoditas komoditas = komoditasRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Komoditas tidak ditemukan dengan ID: " + id));
        return mapToResponse(komoditas);
    }

    @Override
    public KomoditasResponse save(KomoditasRequest request) {
        if (komoditasRepository.existsByKodeKomoditas(request.getKodeKomoditas())) {
            throw new IllegalArgumentException("Kode komoditas sudah terdaftar: " + request.getKodeKomoditas());
        }

        Komoditas komoditas = Komoditas.builder()
                .namaKomoditas(request.getNamaKomoditas())
                .kodeKomoditas(request.getKodeKomoditas())
                .satuan(request.getSatuan())
                .kategori(request.getKategori())
                .hargaReferensi(request.getHargaReferensi())
                .deskripsi(request.getDeskripsi())
                .build();

        Komoditas saved = komoditasRepository.save(komoditas);
        return mapToResponse(saved);
    }

    @Override
    public KomoditasResponse update(Long id, KomoditasRequest request) {
        Komoditas komoditas = komoditasRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Komoditas tidak ditemukan dengan ID: " + id));

        komoditas.setNamaKomoditas(request.getNamaKomoditas());
        komoditas.setSatuan(request.getSatuan());
        komoditas.setKategori(request.getKategori());
        komoditas.setHargaReferensi(request.getHargaReferensi());
        komoditas.setDeskripsi(request.getDeskripsi());

        Komoditas updated = komoditasRepository.save(komoditas);
        return mapToResponse(updated);
    }

    @Override
    public void deleteById(Long id) {
        if (!komoditasRepository.existsById(id)) {
            throw new EntityNotFoundException("Komoditas tidak ditemukan dengan ID: " + id);
        }
        komoditasRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KomoditasResponse> findByKategori(KategoriEnum kategori) {
        return komoditasRepository.findByKategori(kategori).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private KomoditasResponse mapToResponse(Komoditas komoditas) {
        return KomoditasResponse.builder()
                .id(komoditas.getId())
                .namaKomoditas(komoditas.getNamaKomoditas())
                .kodeKomoditas(komoditas.getKodeKomoditas())
                .satuan(komoditas.getSatuan())
                .kategori(komoditas.getKategori())
                .hargaReferensi(komoditas.getHargaReferensi())
                .deskripsi(komoditas.getDeskripsi())
                .totalStok(komoditas.getStokTotal())
                .createdAt(komoditas.getCreatedAt())
                .updatedAt(komoditas.getUpdatedAt())
                .build();
    }

}
