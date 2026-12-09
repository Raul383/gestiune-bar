package com.restaurant.app.repository;

import com.restaurant.app.entity.Factura;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface FacturiRepository extends JpaRepository<Factura, Long>, JpaSpecificationExecutor<Factura> {

    @EntityGraph(attributePaths = "linii")
    Optional<Factura> findCuLiniiById(Long id);

    Optional<Factura> findBySeriaAndNumar(String seria, String numar);

    List<Factura> findAllByComandaId(Long comandaId);
}
