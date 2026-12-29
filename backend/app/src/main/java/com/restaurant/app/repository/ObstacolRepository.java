package com.restaurant.app.repository;

import com.restaurant.app.entity.Obstacol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ObstacolRepository extends JpaRepository<Obstacol, Long> {

    List<Obstacol> findByDeletedFalse();

    Optional<Obstacol> findFirstByDeletedTrueOrderByIdAsc();
}