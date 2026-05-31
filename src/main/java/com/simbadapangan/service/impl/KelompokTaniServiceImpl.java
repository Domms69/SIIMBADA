package com.simbadapangan.service.impl;

import com.simbadapangan.dto.KelompokTaniRequest;
import com.simbadapangan.dto.KelompokTaniResponse;
import com.simbadapangan.dto.PetaniResponse;
import com.simbadapangan.model.entity.KelompokTani;
import com.simbadapangan.repository.KelompokTaniRepository;
import com.simbadapangan.service.KelompokTaniService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation KelompokTaniService - Menerapkan Polymorphism dengan @Override
 * Layanan untuk mengelola data Kelompok Tani
 */
@Service
@RequiredArgsConstructor
@Transactional
public class KelompokTaniServiceImpl implements KelompokTaniService {

    private final KelompokTaniRepository kelompokTaniRepository;

    @Override
    @Transactional(readOnly = true)
    public List<KelompokTaniResponse> findAll() {
        return kelompokTaniRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public KelompokTaniResponse findById(Long id) {
        KelompokTani kelompokTani = kelompokTaniRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Kelompok Tani tidak ditemukan dengan ID: " + id));
        return mapToResponseWithPetani(kelompokTani);
    }

    @Override
    public KelompokTaniResponse save(KelompokTaniRequest request) {
        KelompokTani kelompokTani = new KelompokTani();
        kelompokTani.setNamaKelompok(request.getNamaKelompok());
        kelompokTani.setNamaKetua(request.getNamaKetua());
        kelompokTani.setAlamat(request.getAlamat());
        kelompokTani.setDesa(request.getDesa());
        kelompokTani.setKecamatan(request.getKecamatan());
        kelompokTani.setJumlahAnggota(request.getJumlahAnggota() != null ? request.getJumlahAnggota() : 0);

        KelompokTani saved = kelompokTaniRepository.save(kelompokTani);
        return mapToResponse(saved);
    }

    @Override
    public KelompokTaniResponse update(Long id, KelompokTaniRequest request) {
        KelompokTani kelompokTani = kelompokTaniRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Kelompok Tani tidak ditemukan dengan ID: " + id));

        kelompokTani.setNamaKelompok(request.getNamaKelompok());
        kelompokTani.setNamaKetua(request.getNamaKetua());
        kelompokTani.setAlamat(request.getAlamat());
        kelompokTani.setDesa(request.getDesa());
        kelompokTani.setKecamatan(request.getKecamatan());

        KelompokTani updated = kelompokTaniRepository.save(kelompokTani);
        return mapToResponse(updated);
    }

    @Override
    public void deleteById(Long id) {
        if (!kelompokTaniRepository.existsById(id)) {
            throw new EntityNotFoundException("Kelompok Tani tidak ditemukan dengan ID: " + id);
        }
        kelompokTaniRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KelompokTaniResponse> findByDesa(String desa) {
        return kelompokTaniRepository.findByDesa(desa).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<KelompokTaniResponse> findByKecamatan(String kecamatan) {
        return kelompokTaniRepository.findByKecamatan(kecamatan).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private KelompokTaniResponse mapToResponse(KelompokTani kelompokTani) {
        return KelompokTaniResponse.builder()
                .id(kelompokTani.getId())
                .namaKelompok(kelompokTani.getNamaKelompok())
                .namaKetua(kelompokTani.getNamaKetua())
                .alamat(kelompokTani.getAlamat())
                .desa(kelompokTani.getDesa())
                .kecamatan(kelompokTani.getKecamatan())
                .jumlahAnggota(kelompokTani.getJumlahAnggota())
                .createdAt(kelompokTani.getCreatedAt())
                .updatedAt(kelompokTani.getUpdatedAt())
                .build();
    }

    private KelompokTaniResponse mapToResponseWithPetani(KelompokTani kelompokTani) {
        List<PetaniResponse> daftarPetani = kelompokTani.getPetaniList().stream()
                .map(p -> PetaniResponse.builder()
                        .id(p.getId())
                        .nik(p.getNik())
                        .nama(p.getNama())
                        .alamat(p.getAlamat())
                        .noHp(p.getNoHp())
                        .luasLahan(p.getLuasLahan())
                        .kelompokTaniId(p.getKelompokTani().getId())
                        .namaKelompokTani(p.getKelompokTani().getNamaKelompok())
                        .createdAt(p.getCreatedAt())
                        .updatedAt(p.getUpdatedAt())
                        .build())
                .collect(Collectors.toList());

        return KelompokTaniResponse.builder()
                .id(kelompokTani.getId())
                .namaKelompok(kelompokTani.getNamaKelompok())
                .namaKetua(kelompokTani.getNamaKetua())
                .alamat(kelompokTani.getAlamat())
                .desa(kelompokTani.getDesa())
                .kecamatan(kelompokTani.getKecamatan())
                .jumlahAnggota(kelompokTani.getJumlahAnggota())
                .daftarPetani(daftarPetani)
                .createdAt(kelompokTani.getCreatedAt())
                .updatedAt(kelompokTani.getUpdatedAt())
                .build();
    }

}
