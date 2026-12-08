package com.restaurant.app.dto.dashboard;

import com.restaurant.app.entity.Inventar;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class DateDashboard {

    private BigDecimal totalVanzari;
    private Long numarBonuri;
    private BigDecimal bonMediu;
    private Long comenziDeschise;
    private List<ProdusVandut> produseVandute;
    private List<Inventar> stocuriDeCompletat;
}
