package com.restaurant.app.repository;

import com.restaurant.app.entity.Reteta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RetetaRepository extends JpaRepository<Reteta, Long> {
    List<Reteta> findByMeniu_IdOrderByIdAsc(Long meniuId);
    Optional<Reteta> findByMeniu_IdAndInventar_Id(Long meniuId, Long inventarId);
}