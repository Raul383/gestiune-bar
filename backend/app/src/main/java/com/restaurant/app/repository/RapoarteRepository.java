package com.restaurant.app.repository;

import com.restaurant.app.dto.rapoarte.LinieRaport;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class RapoarteRepository {

    private final JdbcTemplate jdbcTemplate;

    public RapoarteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<LinieRaport> getVanzari(LocalDateTime inceput, LocalDateTime sfarsit) {
        String sql = """
                SELECT DATE(DATE_SUB(data_emiterii, INTERVAL 5 HOUR)) AS denumire,
                       COUNT(*) AS cantitate, NULL AS unitate_masura,
                       SUM(total_plata) AS valoare
                FROM Facturi
                WHERE data_emiterii >= ? AND data_emiterii < ?
                GROUP BY denumire
                ORDER BY denumire
                """;
        return jdbcTemplate.query(sql, this::citesteLinie, inceput, sfarsit);
    }

    public List<LinieRaport> getProduseVandute(LocalDateTime inceput, LocalDateTime sfarsit) {
        String sql = """
                SELECT l.denumire_produs AS denumire,
                       SUM(l.cantitate) AS cantitate, NULL AS unitate_masura,
                       SUM(l.total_linie) AS valoare
                FROM Linii_Factura l
                JOIN Facturi f ON f.id = l.factura_id
                WHERE f.data_emiterii >= ? AND f.data_emiterii < ?
                GROUP BY l.denumire_produs
                ORDER BY cantitate DESC, valoare DESC, denumire
                """;
        return jdbcTemplate.query(sql, this::citesteLinie, inceput, sfarsit);
    }

    public List<LinieRaport> getConsum(LocalDate dataDeLa, LocalDate dataPanaLa) {
        String sql = """
                SELECT i.denumire, SUM(r.cantitate) AS cantitate,
                       r.unitate_masura, NULL AS valoare
                FROM Raport_Consum r
                JOIN Inventar i ON i.id = r.inventar_id
                WHERE r.data_consum >= ? AND r.data_consum <= ?
                GROUP BY i.id, i.denumire, r.unitate_masura
                ORDER BY i.denumire, r.unitate_masura
                """;
        return jdbcTemplate.query(sql, this::citesteLinie, dataDeLa, dataPanaLa);
    }

    public List<LinieRaport> getRisipa(LocalDate dataDeLa, LocalDate dataPanaLa) {
        String sql = """
                SELECT i.denumire, SUM(r.cantitate) AS cantitate,
                       r.unitate_masura, NULL AS valoare
                FROM Risipa r
                JOIN Inventar i ON i.id = r.inventar_id
                WHERE r.data_risipa >= ? AND r.data_risipa <= ?
                GROUP BY i.id, i.denumire, r.unitate_masura
                ORDER BY i.denumire, r.unitate_masura
                """;
        return jdbcTemplate.query(sql, this::citesteLinie, dataDeLa, dataPanaLa);
    }

    private LinieRaport citesteLinie(ResultSet rezultat, int numarRand) throws SQLException {
        return new LinieRaport(rezultat.getString("denumire"),
                rezultat.getBigDecimal("cantitate"), rezultat.getString("unitate_masura"),
                rezultat.getBigDecimal("valoare"));
    }
}
