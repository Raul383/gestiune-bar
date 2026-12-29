
package com.restaurant.app.service;

import com.restaurant.app.dto.MasaConfiguratieRequest;
import com.restaurant.app.entity.Masa;
import com.restaurant.app.repository.MasaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.util.List;

@Service
public class MasaService {

    private final MasaRepository masaRepository;

    public MasaService(MasaRepository masaRepository) {
        this.masaRepository = masaRepository;
    }

    @Transactional(readOnly = true)
    public List<Masa> getMeseActive() {
    	    System.out.println("Se executa interogarea pentru mesele active...");

    	    List<Masa> mese = masaRepository.findByDeletedFalse();

    	    System.out.println("Numar de mese returnate: " + mese.size());

    	    for (Masa masa : mese) {
    	        System.out.println(
    	                "ID: " + masa.getId()
    	                + " | Nume: " + masa.getNume()
    	                + " | Deleted: " + masa.getDeleted()
    	        );
    	    }

    	    return mese;
    	}
    @Transactional
    public Masa creeazaMasaNoua() {
        Masa masa = masaRepository
                .findFirstByDeletedTrueOrderByIdAsc()
                .orElseGet(Masa::new);

        masa.setNume("Masa Noua");
        masa.setDeleted(false);
        masa.setDeletedAt(null);
        masa.setOcupata(false);

        masa.setForma("DREPTUNGHI");
        masa.setCoordX(BigDecimal.ZERO);
        masa.setCoordY(BigDecimal.ZERO);

        masa.setLatime(BigDecimal.ZERO);
        masa.setLungime(BigDecimal.ZERO);
        masa.setRaza(BigDecimal.ZERO);

        return masaRepository.save(masa);
    }

    @Transactional
    public void salveazaConfiguratii(List<MasaConfiguratieRequest> configuratii) {

        List<Masa> meseActive = masaRepository.findByDeletedFalse();

        List<Long> iduriPrimite = configuratii.stream()
                .map(MasaConfiguratieRequest::id)
                .toList();

        for (Masa masa : meseActive) {

            if (!iduriPrimite.contains(masa.getId())) {
                masa.setDeleted(true);
                masa.setDeletedAt(LocalDateTime.now());
                continue;
            }

            MasaConfiguratieRequest config = configuratii.stream()
                    .filter(c -> c.id().equals(masa.getId()))
                    .findFirst()
                    .orElseThrow();

            masa.setForma(config.forma());
            masa.setCoordX(config.coordX());
            masa.setCoordY(config.coordY());
            masa.setLatime(config.latime());
            masa.setLungime(config.lungime());
            masa.setRaza(config.raza());
        }
    }
}
