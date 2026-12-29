
package com.restaurant.app.repository;

import com.restaurant.app.entity.Comanda;
import com.restaurant.app.entity.Comanda.StatusComanda;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface ComandaRepository extends JpaRepository<Comanda, Long> {

    @Query("""
        SELECT DISTINCT c
        FROM Comanda c
        LEFT JOIN FETCH c.masa
        LEFT JOIN FETCH c.linii l
        LEFT JOIN FETCH l.meniu
        WHERE c.id = :id
    """)
    Optional<Comanda> findDetaliiById(@Param("id") Long id);

    @Query("""
        SELECT DISTINCT c
        FROM Comanda c
        LEFT JOIN FETCH c.masa
        LEFT JOIN FETCH c.linii l
        LEFT JOIN FETCH l.meniu
        WHERE c.masa.id = :masaId
        AND c.status = :status
    """)
    Optional<Comanda> findComandaActivaByMasaId(
            @Param("masaId") Long masaId,
            @Param("status") StatusComanda status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Comanda c WHERE c.id = :id")
    Optional<Comanda> findByIdForUpdate(@Param("id") Long id);

    boolean existsByMasaIdAndStatus(Long masaId, StatusComanda status);
    
    @Query("""
        SELECT DISTINCT c.masa.id
        FROM Comanda c
        WHERE c.status = :status
        AND c.masa IS NOT NULL
    """)
    List<Long> findMeseCuComenziActive(
            @Param("status") StatusComanda status
    );
}
