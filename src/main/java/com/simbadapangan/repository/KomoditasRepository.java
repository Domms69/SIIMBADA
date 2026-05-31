package com.simbadapangan.repository;

import com.simbadapangan.model.entity.Komoditas;
import com.simbadapangan.model.enums.KategoriEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KomoditasRepository extends JpaRepository<Komoditas, Long> {

    List<Komoditas> findByKategori(KategoriEnum kategori);

    Optional<Komoditas> findByKodeKomoditas(String kodeKomoditas);

    boolean existsByKodeKomoditas(String kodeKomoditas);

}
