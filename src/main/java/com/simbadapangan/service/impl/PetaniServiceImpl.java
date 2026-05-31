package com.simbadapangan.service.impl;

import com.simbadapangan.dto.PetaniRequest;
import com.simbadapangan.dto.PetaniResponse;
import com.simbadapangan.model.entity.KelompokTani;
import com.simbadapangan.model.entity.Petani;
import com.simbadapangan.repository.KelompokTaniRepository;
import com.simbadapangan.repository.PetaniRepository;
import com.simbadapangan.service.PetaniService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation PetaniService - Menerapkan Polymorphism dengan @Override
 * Layanan untuk mengelola data Petani
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PetaniServiceImpl implements PetaniService {

    private final PetaniRepository petaniRepository;
    private final KelompokTaniRepository kelompokTaniRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PetaniResponse> findAll() {
        return petaniRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PetaniResponse findById(Long id) {
        Petani petani = petaniRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Petani tidak ditemukan dengan ID: " + id));
        return mapToResponse(petani);
    }

    @Override
    public PetaniResponse save(PetaniRequest request) {
        if (petaniRepository.existsByNik(request.getNik())) {
            throw new IllegalArgumentException("NIK sudah terdaftar: " + request.getNik());
        }

        KelompokTani kelompokTani = kelompokTaniRepository.findById(request.getKelompokTaniId())
                .orElseThrow(() -> new EntityNotFoundException("Kelompok Tani tidak ditemukan"));

        Petani petani = Petani.builder()
                .nik(request.getNik())
                .nama(request.getNama())
                .alamat(request.getAlamat())
                .noHp(request.getNoHp())
                .luasLahan(request.getLuasLahan())
                .kelompokTani(kelompokTani)
                .build();

        Petani saved = petaniRepository.save(petani);
        return mapToResponse(saved);
    }

    @Override
    public PetaniResponse update(Long id, PetaniRequest request) {
        Petani petani = petaniRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Petani tidak ditemukan dengan ID: " + id));

        petani.setNama(request.getNama());
        petani.setAlamat(request.getAlamat());
        petani.setNoHp(request.getNoHp());
        petani.setLuasLahan(request.getLuasLahan());

        if (!petani.getKelompokTani().getId().equals(request.getKelompokTaniId())) {
            KelompokTani kelompokTani = kelompokTaniRepository.findById(request.getKelompokTaniId())
                    .orElseThrow(() -> new EntityNotFoundException("Kelompok Tani tidak ditemukan"));
            petani.setKelompokTani(kelompokTani);
        }

        Petani updated = petaniRepository.save(petani);
        return mapToResponse(updated);
    }

    @Override
    public void deleteById(Long id) {
        if (!petaniRepository.existsById(id)) {
            throw new EntityNotFoundException("Petani tidak ditemukan dengan ID: " + id);
        }
        petaniRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PetaniResponse> findByKelompokTani(Long kelompokTaniId) {
        return petaniRepository.findByKelompokTaniId(kelompokTaniId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private PetaniResponse mapToResponse(Petani petani) {
        return PetaniResponse.builder()
                .id(petani.getId())
                .nik(petani.getNik())
                .nama(petani.getNama())
                .alamat(petani.getAlamat())
                .noHp(petani.getNoHp())
                .luasLahan(petani.getLuasLahan())
                .kelompokTaniId(petani.getKelompokTani().getId())
                .namaKelompokTani(petani.getKelompokTani().getNamaKelompok())
                .createdAt(petani.getCreatedAt())
                .updatedAt(petani.getUpdatedAt())
                .build();
    }

}
