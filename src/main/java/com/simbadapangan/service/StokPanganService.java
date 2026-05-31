package com.simbadapangan.service;

import com.simbadapangan.dto.StokPanganRequest;
import com.simbadapangan.dto.StokPanganResponse;

import java.math.BigDecimal;
import java.util.List;

/**
 * Interface StokPanganService - Mendefinisikan kontrak method
 * Penerapan prinsip Interface dari OOP
 */
public interface StokPanganService {

    List<StokPanganResponse> findAll();

    StokPanganResponse findById(Long id);

    StokPanganResponse save(StokPanganRequest request);

    StokPanganResponse update(Long id, StokPanganRequest request);

    void deleteById(Long id);

    List<StokPanganResponse> findByKomoditas(Long komoditasId);

    BigDecimal getTotalStok(Long komoditasId);

}
