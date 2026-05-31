package com.simbadapangan.service;

import com.simbadapangan.dto.PetaniRequest;
import com.simbadapangan.dto.PetaniResponse;

import java.util.List;

/**
 * Interface PetaniService - Mendefinisikan kontrak method
 * Penerapan prinsip Interface dari OOP
 */
public interface PetaniService {

    List<PetaniResponse> findAll();

    PetaniResponse findById(Long id);

    PetaniResponse save(PetaniRequest request);

    PetaniResponse update(Long id, PetaniRequest request);

    void deleteById(Long id);

    List<PetaniResponse> findByKelompokTani(Long kelompokTaniId);

}
