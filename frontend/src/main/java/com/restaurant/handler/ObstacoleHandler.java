package com.restaurant.handler;

import com.restaurant.api.ObstacoleApi;
import com.restaurant.controller.ObstacoleController;
import com.restaurant.dto.ObstacolDto;
import com.restaurant.model.HartaRestaurant;

import javafx.concurrent.Task;

import java.util.List;
import java.util.function.Consumer;

public class ObstacoleHandler {

    private final ObstacoleApi obstacoleApi = new ObstacoleApi();
    private final ObstacoleController obstacoleController = new ObstacoleController();

    public void incarcaObstacole(
            Consumer<List<ObstacolDto>> laSucces,
            Consumer<Throwable> laEroare) {

        Task<List<ObstacolDto>> task = new Task<>() {
            @Override
            protected List<ObstacolDto> call() throws Exception {
                return obstacoleApi.getObstacole();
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

    public void creeazaObstacol(
            Consumer<ObstacolDto> laSucces,
            Consumer<Throwable> laEroare) {

        Task<ObstacolDto> task = new Task<>() {
            @Override
            protected ObstacolDto call() throws Exception {
                return obstacoleApi.creeazaObstacolNou();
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

    public void incarcaObstacole(
            HartaRestaurant hartaRestaurant,
            Consumer<Integer> laSucces,
            Consumer<Throwable> laEroare) {

        incarcaObstacole(
                obstacole -> {
                    int numar = obstacoleController.incarcaObstacole(
                            obstacole,
                            hartaRestaurant
                    );
                    laSucces.accept(numar);
                },
                laEroare
        );
    }
}