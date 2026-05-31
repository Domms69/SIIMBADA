package com.simbadapangan.repository;

import com.simbadapangan.model.entity.Distribusi;
import com.simbadapangan.model.enums.StatusDistribusi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DistribusiRepository extends JpaRepository<Distribusi, Long> {

    List<Distribusi> findByStatus(StatusDistribusi status);

    List<Distribusi> findByKomoditasId(Long komoditasId);

    List<Distribusi> findByPetugasId(Long petugasId);

}
