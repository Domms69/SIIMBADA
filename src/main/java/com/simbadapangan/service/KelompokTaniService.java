package com.simbadapangan.service;

import com.simbadapangan.dto.KelompokTaniRequest;
import com.simbadapangan.dto.KelompokTaniResponse;

import java.util.List;

/**
 * Interface KelompokTaniService - Mendefinisikan kontrak method
 * Penerapan prinsip Interface dari OOP
 */
public interface KelompokTaniService {

    List<KelompokTaniResponse> findAll();

    KelompokTaniResponse findById(Long id);

    KelompokTaniResponse save(KelompokTaniRequest request);

    KelompokTaniResponse update(Long id, KelompokTaniRequest request);

    void deleteById(Long id);

    List<KelompokTaniResponse> findByDesa(String desa);

    List<KelompokTaniResponse> findByKecamatan(String kecamatan);

}
