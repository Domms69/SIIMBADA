package com.simbadapangan.repository;

import com.simbadapangan.model.entity.Petani;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PetaniRepository extends JpaRepository<Petani, Long> {

    List<Petani> findByKelompokTaniId(Long kelompokTaniId);

    Optional<Petani> findByNik(String nik);

    boolean existsByNik(String nik);

}
