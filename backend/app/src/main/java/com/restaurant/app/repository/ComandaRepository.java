
package com.restaurant.app.repository;

import com.restaurant.app.entity.Comanda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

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
}
