package com.restaurant.app.repository;

import com.restaurant.app.entity.ComandaLinie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComandaLinieRepository
        extends JpaRepository<ComandaLinie, Long> {

    @Query("""
        SELECT cl
        FROM ComandaLinie cl
        JOIN FETCH cl.meniu
        WHERE cl.comanda.id = :comandaId
    """)
    List<ComandaLinie> findByComandaIdWithMeniu(
        @Param("comandaId") Long comandaId
    );
}