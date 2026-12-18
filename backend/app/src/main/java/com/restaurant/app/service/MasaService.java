
package com.restaurant.app.service;

import com.restaurant.app.entity.Masa;
import com.restaurant.app.repository.MasaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    
}
