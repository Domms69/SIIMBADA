package com.simbadapangan.service;

import com.simbadapangan.dto.BatalDistribusiRequest;
import com.simbadapangan.dto.DistribusiRequest;
import com.simbadapangan.dto.DistribusiResponse;
import com.simbadapangan.model.enums.StatusDistribusi;

import java.util.List;

/**
 * Interface DistribusiService - Mendefinisikan kontrak method
 * Penerapan prinsip Interface dari OOP
 * Method konfirmasi() dan batalkan() = Polymorphism
 */
public interface DistribusiService {

    List<DistribusiResponse> findAll();

    DistribusiResponse findById(Long id);

    DistribusiResponse create(DistribusiRequest request);

    DistribusiResponse update(Long id, DistribusiRequest request);

    DistribusiResponse konfirmasi(Long id);

    DistribusiResponse batalkan(Long id, BatalDistribusiRequest request);

    void deleteById(Long id);

    List<DistribusiResponse> findByStatus(StatusDistribusi status);

}
