package com.restaurant.app.repository;

import com.restaurant.app.entity.Reteta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RetetaRepository extends JpaRepository<Reteta, Long> {

    List<Reteta> findByMeniu_IdOrderByIdAsc(Long meniuId);

    Optional<Reteta> findByMeniu_IdAndInventar_Id(Long meniuId, Long inventarId);

    @Query("""
            SELECT r
            FROM Reteta r
            JOIN FETCH r.meniu
            JOIN FETCH r.inventar
            ORDER BY r.meniu.denumire ASC, r.inventar.denumire ASC
            """)
    List<Reteta> findAllWithDetails();

    @Query("""
            SELECT r
            FROM Reteta r
            JOIN FETCH r.meniu
            JOIN FETCH r.inventar
            WHERE r.meniu.id = :meniuId
            ORDER BY r.inventar.denumire ASC
            """)
    List<Reteta> findByMeniuIdWithDetails(@Param("meniuId") Long meniuId);

    @Query("""
            SELECT r
            FROM Reteta r
            JOIN FETCH r.meniu
            JOIN FETCH r.inventar
            WHERE r.id = :id
            """)
    Optional<Reteta> findByIdWithDetails(@Param("id") Long id);
}