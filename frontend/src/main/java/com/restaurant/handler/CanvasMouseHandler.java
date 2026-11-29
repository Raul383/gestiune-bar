
package com.restaurant.handler;

import com.restaurant.model.HartaRestaurant;
import com.restaurant.model.Point;
import com.restaurant.model.Shape;
import com.restaurant.renderer.RestaurantRenderer;
import com.restaurant.renderer.RestaurantTransform;

import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseEvent;


public final class CanvasMouseHandler {

    // Singleton
    private static final CanvasMouseHandler INSTANCE =
            new CanvasMouseHandler();

    // Referinte necesare interactiunii
    private Canvas canvas;
    private HartaRestaurant hartaRestaurant;
    private RestaurantTransform restaurantTransform;

    // Starea selectiei si a drag-and-drop-ului
    private Shape elementSelectat;
    private Shape elementGhost;

    private Point punctInitialMouse;
    private boolean dragging;

    private boolean moveEnabled = true;

    private static double  RESTAURANT_MARGIN = 5;

    // Constructor privat
    private CanvasMouseHandler() {
    }

    public static CanvasMouseHandler getInstance() {
        return INSTANCE;
    }

    public static void setMargin(double margin){
        RESTAURANT_MARGIN = margin;
    }

    // Configurarea Canvas-ului
    public void configure(
            Canvas canvas,
            HartaRestaurant hartaRestaurant,
            RestaurantTransform restaurantTransform) {

        this.canvas = canvas;
        this.hartaRestaurant = hartaRestaurant;
        this.restaurantTransform = restaurantTransform;

        canvas.setOnMousePressed(this::handleMousePressed);
        canvas.setOnMouseDragged(this::handleMouseDragged);
        canvas.setOnMouseReleased(this::handleMouseReleased);
    }

    // Apasarea mouse-ului
    private void handleMousePressed(MouseEvent event) {
        if (restaurantTransform == null) return;

        punctInitialMouse = restaurantTransform.pixelsToMeters(
                event.getX(),
                event.getY()
        );

        elementSelectat = hartaRestaurant.gasesteElementLa(
                punctInitialMouse.getX(),
                punctInitialMouse.getY()
        );

        //dragging = elementSelectat != null;
        dragging = moveEnabled && elementSelectat != null;

        if (dragging) {
            // Copia rămâne separată de obiectul din model.
            elementGhost = elementSelectat.copy();
            redraw();
        }
    }

    // Deplasarea mouse-ului
    private void handleMouseDragged(MouseEvent event) {
        if (!dragging || restaurantTransform == null) return;

        if (moveEnabled){

            Point punctCurentMouse = restaurantTransform.pixelsToMeters(
                    event.getX(),
                    event.getY()
            );

            double deltaX = punctCurentMouse.getX() - punctInitialMouse.getX();
            double deltaY = punctCurentMouse.getY() - punctInitialMouse.getY();

            elementGhost = elementSelectat.copy();
            elementGhost.muta(deltaX, deltaY);
        }
        redraw();
        // Urmeaza sa implementam deplasarea temporara.
    }

    // Eliberarea mouse-ului
    private void handleMouseReleased(MouseEvent event) {
        if (!dragging || restaurantTransform == null) return;

        if (moveEnabled){
            Point punctFinalMouse = restaurantTransform.pixelsToMeters(
                    event.getX(),
                    event.getY()
            );

            double dx = punctFinalMouse.getX() - punctInitialMouse.getX();
            double dy = punctFinalMouse.getY() - punctInitialMouse.getY();

            boolean mutareReusita = hartaRestaurant.moveElement(
                    elementSelectat,
                    dx,
                    dy
            );

            if (!mutareReusita) {
                System.out.println("Mutare invalida!");
            }
        }

        dragging = false;
        punctInitialMouse = null;

        dragging = false;
        elementGhost = null;

        redraw();
        //punctInitialElement = null;

        // Aici vom solicita redesenarea Canvas-ului.
    }

    public void setRestaurantTransform(RestaurantTransform restaurantTransform) {
        this.restaurantTransform = restaurantTransform;
    }

    public void setMoveEnabled(boolean enabled) {
        this.moveEnabled = enabled;
        System.out.println("Mutare activată: " + moveEnabled);
    }


    public Shape getElementGhost() {
        return elementGhost;
    }

    public Shape getElementSelectat() {
        return elementSelectat;
    }

    public static  double getMargin()
    {
        return  RESTAURANT_MARGIN;
    }

    private void redraw() {
        if (canvas == null || restaurantTransform == null) return;

        RestaurantRenderer.drawRestaurant(
            canvas,
            hartaRestaurant,
            restaurantTransform,
            elementSelectat,
            elementGhost,
            RESTAURANT_MARGIN
        );
    }

}
