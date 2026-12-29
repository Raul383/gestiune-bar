package com.restaurant.app.repository;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import com.restaurant.app.entity.Masa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MasaRepository extends JpaRepository<Masa, Long> {

    List<Masa> findByDeletedFalse();
    

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Masa m WHERE m.id = :id")
    Optional<Masa> findByIdForUpdate(@Param("id") Long id);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT m
        FROM Masa m
        WHERE m.deleted = true
        ORDER BY m.id ASC
    """)
    List<Masa> findMeseSterseForUpdate();
        
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Masa> findFirstByDeletedTrueOrderByIdAsc();
}
