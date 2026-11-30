package com.example.keycloakexample.basvuru.repository;

import com.example.keycloakexample.basvuru.BasvuruDurumu;
import com.example.keycloakexample.basvuru.entity.Basvuru;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BasvuruRepository extends JpaRepository<Basvuru, Long> {

    boolean existsByIdAndSahipId(Long id, String sahipId);

    @EntityGraph(attributePaths = "aracTipi")
    Optional<Basvuru> findWithAracTipiById(Long id);

    @EntityGraph(attributePaths = "aracTipi")
    Page<Basvuru> findBySahipId(String sahipId, Pageable pageable);

    @EntityGraph(attributePaths = "aracTipi")
    Page<Basvuru> findByDurum(BasvuruDurumu durum, Pageable pageable);

    @EntityGraph(attributePaths = "aracTipi")
    Page<Basvuru> findAll(Pageable pageable);

    long countByDurum(BasvuruDurumu durum);
}