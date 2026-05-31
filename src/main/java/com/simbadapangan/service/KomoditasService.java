package com.simbadapangan.service;

import com.simbadapangan.dto.KomoditasRequest;
import com.simbadapangan.dto.KomoditasResponse;
import com.simbadapangan.model.enums.KategoriEnum;

import java.util.List;

/**
 * Interface KomoditasService - Mendefinisikan kontrak method
 * Penerapan prinsip Interface dari OOP
 */
public interface KomoditasService {

    List<KomoditasResponse> findAll();

    KomoditasResponse findById(Long id);

    KomoditasResponse save(KomoditasRequest request);

    KomoditasResponse update(Long id, KomoditasRequest request);

    void deleteById(Long id);

    List<KomoditasResponse> findByKategori(KategoriEnum kategori);

}
