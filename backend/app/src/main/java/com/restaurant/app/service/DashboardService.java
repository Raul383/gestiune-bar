package com.restaurant.app.service;

import com.restaurant.app.dto.dashboard.DateDashboard;
import com.restaurant.app.repository.DashboardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final DashboardRepository dashboardRepository;
    private final InventarService inventarService;

    public DashboardService(DashboardRepository dashboardRepository, InventarService inventarService) {
        this.dashboardRepository = dashboardRepository;
        this.inventarService = inventarService;
    }

    public DateDashboard getDashboard() {
        // Ziua incepe la 05:00 si se termina la 05:00 in ziua urmatoare.
        LocalDateTime acum = LocalDateTime.now();
        LocalDateTime inceput = acum.toLocalDate().atTime(5, 0);
        if (acum.isBefore(inceput)) {
            inceput = inceput.minusDays(1);
        }
        LocalDateTime sfarsit = inceput.plusDays(1);

        DateDashboard date = dashboardRepository.getStatisticiBonuri(inceput, sfarsit);
        date.setComenziDeschise(dashboardRepository.getComenziDeschise());
        date.setProduseVandute(dashboardRepository.getProduseVandute(inceput, sfarsit));
        date.setStocuriDeCompletat(inventarService.cautaInventar(null, true));
        return date;
    }
}
