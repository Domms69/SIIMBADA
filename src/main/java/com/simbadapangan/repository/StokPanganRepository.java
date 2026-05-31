package com.simbadapangan.repository;

import com.simbadapangan.model.entity.StokPangan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface StokPanganRepository extends JpaRepository<StokPangan, Long> {

    List<StokPangan> findByKomoditasId(Long komoditasId);

    List<StokPangan> findByLokasiGudang(String lokasiGudang);

    @Query("SELECT SUM(s.jumlahStok) FROM StokPangan s WHERE s.komoditas.id = :komoditasId")
    BigDecimal getTotalStokByKomoditasId(@Param("komoditasId") Long komoditasId);

}
