
package com.restaurant.handler;

import com.restaurant.api.MeseApi;
import com.restaurant.controller.MeseController;
import com.restaurant.dto.MasaDto;
import com.restaurant.model.HartaRestaurant;

import javafx.concurrent.Task;

import java.util.List;
import java.util.function.Consumer;

public class MeseHandler {

    private final MeseApi meseApi = new MeseApi();
    private final MeseController meseController = new MeseController();

    public void incarcaMese(
            HartaRestaurant hartaRestaurant,
            Consumer<Integer> laSucces,
            Consumer<Throwable> laEroare) {

        Task<List<MasaDto>> task = new Task<>() {
            @Override
            protected List<MasaDto> call() throws Exception {
                return meseApi.getMese();
            }
        };

        task.setOnSucceeded(event -> {
            int numarMese = meseController.incarcaMese(
                    task.getValue(),
                    hartaRestaurant
            );
            laSucces.accept(numarMese);
        });

        task.setOnFailed(event ->
                laEroare.accept(task.getException())
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    public void creeazaMasa(
            Consumer<MasaDto> laSucces,
            Consumer<Throwable> laEroare) {

        Task<MasaDto> task = new Task<>() {
            @Override
            protected MasaDto call() throws Exception {
                return meseApi.creeazaMasaNoua();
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

    public void actualizeazaNume(
        Long masaId,
        String numeNou,
        Runnable laSucces,
        Consumer<Throwable> laEroare) {

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                meseApi.actualizeazaNume(masaId, numeNou);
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
}