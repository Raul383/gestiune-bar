package com.restaurant.app.config;

import com.restaurant.app.entity.NumerotareFactura;
import com.restaurant.app.repository.NumerotareFacturaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class InitializareNumerotareFacturi implements ApplicationRunner {

    private final NumerotareFacturaRepository repository;

    @Value("${restaurant.factura.seria}")
    private String seria;

    @Value("${restaurant.factura.numar-start}")
    private Long numarStart;

    public InitializareNumerotareFacturi(
            NumerotareFacturaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!repository.existsById(seria)) {
            NumerotareFactura numerotare = new NumerotareFactura();
            numerotare.setSeria(seria);
            numerotare.setUltimulNumar(numarStart - 1);

            repository.save(numerotare);
        }
    }
}