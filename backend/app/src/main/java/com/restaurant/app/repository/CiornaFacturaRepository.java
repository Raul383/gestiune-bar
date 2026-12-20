package com.restaurant.app.repository;

import com.restaurant.app.entity.CiornaFactura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface CiornaFacturaRepository
        extends JpaRepository<CiornaFactura, Long> {

    List<CiornaFactura> findByComandaIdOrderByNumarCiornaAsc(Long comandaId);

    void deleteByComandaId(Long comandaId);
}
