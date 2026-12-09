package com.restaurant.app.repository;

import com.restaurant.app.dto.dashboard.DateDashboard;
import com.restaurant.app.dto.dashboard.ProdusVandut;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class DashboardRepository {

    private final JdbcTemplate jdbcTemplate;

    public DashboardRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public DateDashboard getStatisticiBonuri(LocalDateTime inceput, LocalDateTime sfarsit) {
        String sql = """
                SELECT COALESCE(SUM(total_plata), 0) AS total_vanzari,
                       COUNT(*) AS numar_bonuri,
                       COALESCE(ROUND(AVG(total_plata), 2), 0) AS bon_mediu
                FROM Facturi
                WHERE data_emiterii >= ? AND data_emiterii < ?
                """;

        return jdbcTemplate.queryForObject(sql, (rezultat, numarRand) -> {
            DateDashboard date = new DateDashboard();
            date.setTotalVanzari(rezultat.getBigDecimal("total_vanzari"));
            date.setNumarBonuri(rezultat.getLong("numar_bonuri"));
            date.setBonMediu(rezultat.getBigDecimal("bon_mediu"));
            return date;
        }, inceput, sfarsit);
    }

    public Long getComenziDeschise() {
        String sql = "SELECT COUNT(*) FROM Comenzi WHERE status = 'deschisa'";
        return jdbcTemplate.queryForObject(sql, Long.class);
    }

    public List<ProdusVandut> getProduseVandute(LocalDateTime inceput, LocalDateTime sfarsit) {
        String sql = """
                SELECT l.denumire_produs AS denumire,
                       SUM(l.cantitate) AS cantitate,
                       SUM(l.total_linie) AS valoare
                FROM Linii_Factura l
                JOIN Facturi f ON f.id = l.factura_id
                WHERE f.data_emiterii >= ? AND f.data_emiterii < ?
                GROUP BY l.denumire_produs
                ORDER BY cantitate DESC, valoare DESC, denumire ASC
                LIMIT 5
                """;

        return jdbcTemplate.query(sql, (rezultat, numarRand) -> new ProdusVandut(
                rezultat.getString("denumire"),
                rezultat.getBigDecimal("cantitate"),
                rezultat.getBigDecimal("valoare")
        ), inceput, sfarsit);
    }
}
