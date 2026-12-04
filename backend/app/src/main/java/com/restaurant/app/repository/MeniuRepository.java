package com.restaurant.app.repository;

import com.restaurant.app.entity.Meniu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeniuRepository extends JpaRepository<Meniu, Long> {

    List<Meniu> findByDeletedFalse();

    List<Meniu> findByDeletedFalseAndDisponibilTrue();
}