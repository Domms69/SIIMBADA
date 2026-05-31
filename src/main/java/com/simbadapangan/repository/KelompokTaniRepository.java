package com.simbadapangan.repository;

import com.simbadapangan.model.entity.KelompokTani;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KelompokTaniRepository extends JpaRepository<KelompokTani, Long> {

    List<KelompokTani> findByDesa(String desa);

    List<KelompokTani> findByKecamatan(String kecamatan);

    List<KelompokTani> findByDesaAndKecamatan(String desa, String kecamatan);

}
