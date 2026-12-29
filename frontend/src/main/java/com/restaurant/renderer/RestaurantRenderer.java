
package com.restaurant.renderer;

import com.restaurant.model.HartaRestaurant;
import com.restaurant.model.Shape;

import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;
import javafx.scene.canvas.GraphicsContext;

import java.util.Set;
import com.restaurant.model.Circle;
import com.restaurant.model.Rectangle;
import com.restaurant.model.Point;

public class RestaurantRenderer {

    private static final CircleRender CIRCLE_RENDER = new CircleRender();
    private static final RectangleRender RECTANGLE_RENDER = new RectangleRender();
    private static final MasaTextHandler MASA_TEXT_HANDLER = new MasaTextHandler();

    // metoda scrisa in 26 NOV 2026
    public static void drawShape(
            GraphicsContext gc,
            Shape shape,
            RestaurantTransform transform) {

        if (shape instanceof com.restaurant.model.Circle circle) {
            CIRCLE_RENDER.draw(gc, circle, transform);
        } else if (shape instanceof com.restaurant.model.Rectangle rectangle) {
            RECTANGLE_RENDER.draw(gc, rectangle, transform);
        }
    }

    public static void drawRestaurant(
            Canvas canvas,
            HartaRestaurant restaurant,
            RestaurantTransform transform,
            Shape elementSelectat,
            Set<Long> meseCuComenziActive,
            double margin) {

        double lungime = restaurant.getLungime();
        double latime = restaurant.getInaltime();

        double canvasWidth = canvas.getWidth();
        double canvasHeight = canvas.getHeight();


        double availableWidth = canvasWidth - 2 * margin;
        double availableHeight = canvasHeight - 2 * margin;

        // Scara: pixeli pentru un metru
        double scale = Math.min(
            availableWidth / lungime,
            availableHeight / latime
        );

        // Dimensiunile restaurantului în pixeli
        double pixelWidth = lungime * scale;
        double pixelHeight = latime * scale;

        // Centrare în Canvas
        double x = (canvasWidth - pixelWidth) / 2;
        double y = (canvasHeight - pixelHeight) / 2;

        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Curățăm Canvas-ul
        gc.clearRect(0, 0, canvasWidth, canvasHeight);

        // Stil contur
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);

        // Desenăm restaurantul
        gc.strokeRect(x, y, pixelWidth, pixelHeight);

        // Desenăm obstacolele cu roșu
        gc.setStroke(Color.RED);
        gc.setLineWidth(2);

        for (Shape obstacol : restaurant.getObstacole()) {
            drawShape(gc, obstacol, transform);
        }

        // Desenăm mesele cu albastru
        gc.setStroke(Color.BLUE);
        gc.setLineWidth(2);

        for (Shape masa : restaurant.getMese()) {
            Color culoare = meseCuComenziActive.contains(masa.getId())
                            ? Color.rgb(255, 100, 100, 0.3)
                            : Color.rgb(100, 210, 130, 0.3);

            coloreazaMasa(gc, masa, transform, culoare);
            drawShape(gc, masa, transform);
            MASA_TEXT_HANDLER.draw(gc, masa, transform);
        }

        gc.setStroke(Color.GOLD);
        gc.setLineWidth(3);
        
        drawShape(gc, elementSelectat, transform);

    }

    public static void drawRestaurant(
            Canvas canvas,
            HartaRestaurant restaurant,
            RestaurantTransform transform,
            Shape elementSelectat,
            Shape elementGhost,
            Set<Long> meseCuComenziActive,
            double margin) {

        // Desenarea normală a restaurantului
        drawRestaurant(
                canvas,
                restaurant,
                transform,
                elementSelectat,
                meseCuComenziActive,
                margin
        );

        // Desenarea copiei temporare
        if (elementGhost != null) {
            GraphicsContext gc = canvas.getGraphicsContext2D();

            gc.save();

            gc.setGlobalAlpha(0.65);
            gc.setStroke(Color.DARKGREEN);
            gc.setLineWidth(2.5);
            gc.setLineDashes(8, 5);

            drawShape(gc, elementGhost, transform);

            gc.restore();
        }
    }

    private static void coloreazaMasa(
            GraphicsContext gc,
            Shape masa,
            RestaurantTransform transform,
            Color culoare) {

        gc.setFill(culoare);

        if (masa instanceof Circle circle) {
            Point center = transform.metersToPixels(
                    circle.getX(),
                    circle.getY()
            );

            double radius = transform.metersToPixelsDistance(
                    circle.getRadius()
            );

            gc.fillOval(
                    center.getX() - radius,
                    center.getY() - radius,
                    radius * 2,
                    radius * 2
            );

        } else if (masa instanceof Rectangle rectangle) {
            Point topLeft = transform.metersToPixels(
                    rectangle.getXMin(),
                    rectangle.getYMin()
            );

            Point bottomRight = transform.metersToPixels(
                    rectangle.getXMax(),
                    rectangle.getYMax()
            );

            gc.fillRect(
                    topLeft.getX(),
                    topLeft.getY(),
                    bottomRight.getX() - topLeft.getX(),
                    bottomRight.getY() - topLeft.getY()
            );
        }
    }

}
