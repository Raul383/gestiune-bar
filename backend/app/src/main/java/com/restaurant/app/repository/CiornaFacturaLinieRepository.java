package com.restaurant.app.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import com.restaurant.app.entity.CiornaFacturaLinie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CiornaFacturaLinieRepository
        extends JpaRepository<CiornaFacturaLinie, Long> {

    @Query("SELECT COALESCE(SUM(c.cantitate), 0) FROM CiornaFacturaLinie c WHERE c.comandaLinie.id = :linieId")
    BigDecimal cantitateRepartizata(@Param("linieId") Long linieId);
}
