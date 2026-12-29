package com.restaurant.app.repository;

import com.restaurant.app.entity.Risipa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RisipaRepository extends JpaRepository<Risipa, Long> {

    Optional<Risipa> findByInventar_IdAndDataRisipa(Long inventarId, LocalDate dataRisipa);

    @Query("""
            SELECT r
            FROM Risipa r
            JOIN FETCH r.inventar
            WHERE (:deLa IS NULL OR r.dataRisipa >= :deLa)
              AND (:panaLa IS NULL OR r.dataRisipa <= :panaLa)
            ORDER BY r.dataRisipa DESC, r.inventar.denumire ASC
            """)
    List<Risipa> findAllWithDetails(@Param("deLa") LocalDate deLa, @Param("panaLa") LocalDate panaLa);

    @Query("""
            SELECT r
            FROM Risipa r
            JOIN FETCH r.inventar
            WHERE r.id = :id
            """)
    Optional<Risipa> findByIdWithDetails(@Param("id") Long id);
}