package com.restaurant.model.facturi;

import java.time.LocalDate;

public class FiltreFacturi {
    private String seria;
    private String numar;
    private String client;
    private LocalDate dataDeLa;
    private LocalDate dataPanaLa;

    public FiltreFacturi() {
        seria = null;
        numar = null;
        client = null;
        dataDeLa = null;
        dataPanaLa = null;
    }

    public void afiseazaFiltre(){
        System.out.println("filtre---------------------");
        System.out.println("seria: " + seria);
        System.out.println("numar: " + numar);
        System.out.println("client: " + client);
        System.out.println("dataDeLa: " + dataDeLa);
        System.out.println("dataPanaLa: " + dataPanaLa);
    }
    public String getSeria() {
        return seria;
    }

    public void setSeria(String seria) {
        this.seria = seria;
    }

    public String getNumar() {
        return numar;
    }

    public void setNumar(String numar) {
        this.numar = numar;
    }

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

    public LocalDate getDataDeLa() {
        return dataDeLa;
    }

    public void setDataDeLa(LocalDate dataDeLa) {
        this.dataDeLa = dataDeLa;
    }

    public LocalDate getDataPanaLa() {
        return dataPanaLa;
    }

    public void setDataPanaLa(LocalDate dataPanaLa) {
        this.dataPanaLa = dataPanaLa;
    }

    public void clear() {
        seria = null;
        numar = null;
        client = null;
        dataDeLa = null;
        dataPanaLa = null;
    }
}
