package com.restaurant.app.repository;

import com.restaurant.app.entity.NumerotareFactura;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface NumerotareFacturaRepository
        extends JpaRepository<NumerotareFactura, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT n FROM NumerotareFactura n WHERE n.seria = :seria")
    Optional<NumerotareFactura> findBySeriaForUpdate(
            @Param("seria") String seria
    );
}