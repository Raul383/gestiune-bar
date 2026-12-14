package com.restaurant.app.repository;

import com.restaurant.app.entity.Masa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MasaRepository extends JpaRepository<Masa, Long> {

    List<Masa> findByDeletedFalse();
    
}
