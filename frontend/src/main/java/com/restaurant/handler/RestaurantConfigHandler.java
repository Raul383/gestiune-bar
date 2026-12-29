package com.restaurant.handler;

import com.restaurant.api.InterfataMeseApi;
import com.restaurant.api.MeseApi;
import com.restaurant.api.ObstacoleApi;
import com.restaurant.dto.MasaConfiguratieRequest;
import com.restaurant.dto.ObstacolConfiguratieRequest;
import com.restaurant.model.HartaRestaurant;
import com.restaurant.model.Shape;
import javafx.concurrent.Task;

import java.util.List;
import java.util.function.Consumer;

public class RestaurantConfigHandler {

    private final InterfataMeseApi interfataApi = new InterfataMeseApi();

    private final MeseApi meseApi = new MeseApi();
    private final ObstacoleApi obstacoleApi = new ObstacoleApi();

    public void incarcaConfiguratie(
            Consumer<HartaRestaurant> laSucces,
            Consumer<Throwable> laEroare) {

        Task<HartaRestaurant> task = new Task<>() {
            @Override
            protected HartaRestaurant call() throws Exception {
                return interfataApi.loadRestaurant();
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

    public void salveazaElemente(
            List<MasaConfiguratieRequest> configuratiiMese,
            List<ObstacolConfiguratieRequest> configuratiiObstacole,
            Runnable laSucces,
            Consumer<Throwable> laEroare) {

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                meseApi.salveazaConfiguratii(configuratiiMese);
                obstacoleApi.salveazaConfiguratii(configuratiiObstacole);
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

    public void salveazaRedimensionare(
            List<Shape> elementeIesite,
            double lungime,
            double inaltime,
            Consumer<Void> laSucces,
            Consumer<String> laAtentionare,
            Consumer<Throwable> laEroare) {

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {

                for (Shape element : elementeIesite) {
                    if (element.getId() != null
                            && interfataApi.areComandaActiva(element.getId())) {

                        throw new IllegalStateException(
                                "Masa " + element.getId() + " are o comandă activă."
                        );
                    }
                }

                interfataApi.salveazaConfiguratie(lungime, inaltime);
                return null;
            }
        };

        task.setOnSucceeded(event -> laSucces.accept(null));

        task.setOnFailed(event -> {
            Throwable eroare = task.getException();

            if (eroare instanceof IllegalStateException) {
                laAtentionare.accept(eroare.getMessage());
            } else {
                laEroare.accept(eroare);
            }
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }
}