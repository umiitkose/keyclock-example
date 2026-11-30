package com.example.keycloakexample.aractipi.repository;

import com.example.keycloakexample.aractipi.entity.AracTipi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AracTipiRepository extends JpaRepository<AracTipi, Long> {
    List<AracTipi> findAllByAktifTrueOrderByAdAsc();

    List<AracTipi> findAllByOrderByAdAsc();

    boolean existsByKod(String kod);

    boolean existsByKodAndIdNot(String kod, Long id);
}