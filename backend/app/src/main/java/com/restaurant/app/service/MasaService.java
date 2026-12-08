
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
        return masaRepository.findByDeletedFalse();
    }
}
