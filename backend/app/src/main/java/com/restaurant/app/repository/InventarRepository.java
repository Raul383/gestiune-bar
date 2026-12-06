package com.restaurant.app.repository;

import com.restaurant.app.entity.Inventar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface InventarRepository extends JpaRepository<Inventar, Long>, JpaSpecificationExecutor<Inventar> {

    List<Inventar> findByDeletedFalseOrderByDenumireAsc();
}