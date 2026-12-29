package com.restaurant.app.service;

import com.restaurant.app.dto.ObstacolConfiguratieRequest;
import com.restaurant.app.entity.Obstacol;
import com.restaurant.app.repository.ObstacolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.restaurant.app.dto.ObstacolConfiguratieRequest;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ObstacolService {

    private final ObstacolRepository obstacolRepository;

    public ObstacolService(ObstacolRepository obstacolRepository) {
        this.obstacolRepository = obstacolRepository;
    }

    @Transactional(readOnly = true)
    public List<Obstacol> getObstacoleActive() {
        return obstacolRepository.findByDeletedFalse();
    }

    @Transactional
    public Obstacol creeazaObstacolNou() {
        Obstacol obstacol = obstacolRepository
                .findFirstByDeletedTrueOrderByIdAsc()
                .orElseGet(Obstacol::new);

        obstacol.setDeleted(false);
        obstacol.setDeletedAt(null);
        obstacol.setForma("DREPTUNGHI");
        obstacol.setCoordX(BigDecimal.ZERO);
        obstacol.setCoordY(BigDecimal.ZERO);
        obstacol.setLatime(BigDecimal.ZERO);
        obstacol.setLungime(BigDecimal.ZERO);
        obstacol.setRaza(BigDecimal.ZERO);

        return obstacolRepository.save(obstacol);
    }

    @Transactional
    public void salveazaConfiguratii(List<ObstacolConfiguratieRequest> configuratii) {
        if (configuratii == null || configuratii.isEmpty()) {
            return;
        }
        
        List<Obstacol> obstacoleActive = obstacolRepository.findByDeletedFalse();

        Set<Long> iduriPrimite = configuratii.stream()
                .map(ObstacolConfiguratieRequest::id)
                .collect(Collectors.toSet());

        for (Obstacol obstacol : obstacoleActive) {
            if (!iduriPrimite.contains(obstacol.getId())) {
                obstacol.setDeleted(true);
                obstacol.setDeletedAt(LocalDateTime.now());
                continue;
            }

            ObstacolConfiguratieRequest config = configuratii.stream()
                    .filter(c -> c.id().equals(obstacol.getId()))
                    .findFirst()
                    .orElseThrow();

            obstacol.setForma(config.forma());
            obstacol.setCoordX(config.coordX());
            obstacol.setCoordY(config.coordY());
            obstacol.setLatime(config.latime());
            obstacol.setLungime(config.lungime());
            obstacol.setRaza(config.raza());
        }
    }
}