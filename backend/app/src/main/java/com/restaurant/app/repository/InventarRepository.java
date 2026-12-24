package com.restaurant.app.repository;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import com.restaurant.app.entity.Inventar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface InventarRepository extends JpaRepository<Inventar, Long>, JpaSpecificationExecutor<Inventar> {

    List<Inventar> findByDeletedFalseOrderByDenumireAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventar i WHERE i.id = :id")
    Optional<Inventar> findByIdForUpdate(@Param("id") Long id);
}
