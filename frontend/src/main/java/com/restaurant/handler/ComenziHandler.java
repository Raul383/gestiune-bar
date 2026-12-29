package com.restaurant.handler;

import com.restaurant.api.ComandaApi;
import com.restaurant.api.CiorneApi;
import com.restaurant.dto.ComandaDto;
import com.restaurant.model.comanda.Comanda;
import com.restaurant.model.comanda.CiornaFactura;

import javafx.concurrent.Task;

import java.util.List;
import java.util.function.Consumer;

public class ComenziHandler {

    private final ComandaApi comandaApi = new ComandaApi();
    private final CiorneApi ciorneApi = new CiorneApi();

    public void incarcaComanda(
            Long masaId,
            Consumer<DateComanda> laSucces,
            Consumer<Throwable> laEroare) {

        Task<DateComanda> task = new Task<>() {
            @Override
            protected DateComanda call() throws Exception {

                ComandaDto dto = comandaApi.getComandaActiva(masaId);

                if (dto == null) {
                    return null;
                }

                Comanda comanda = dto.toModel();

                List<CiornaFactura> ciorne =
                        ciorneApi.getCiorne(comanda.getId());

                return new DateComanda(comanda, ciorne);
            }
        };

        task.setOnSucceeded(event ->
                laSucces.accept(task.getValue())
        );

        task.setOnFailed(event ->
                laEroare.accept(task.getException())
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    public void deschideComanda(
        Long masaId,
        Runnable laSucces,
        Consumer<Throwable> laEroare) {

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                comandaApi.deschideComanda(masaId);
                return null;
            }
        };

        task.setOnSucceeded(event -> laSucces.run());

        task.setOnFailed(event ->
                laEroare.accept(task.getException())
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    public void incarcaMeseCuComenziActive(
            Consumer<List<Long>> laSucces,
            Consumer<Throwable> laEroare) {

        Task<List<Long>> task = new Task<>() {
            @Override
            protected List<Long> call() throws Exception {
                return comandaApi.getMeseCuComenziActive();
            }
        };

        task.setOnSucceeded(event ->
                laSucces.accept(task.getValue())
        );

        task.setOnFailed(event ->
                laEroare.accept(task.getException())
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    public record DateComanda(
            Comanda comanda,
            List<CiornaFactura> ciorne
    ) {}
}