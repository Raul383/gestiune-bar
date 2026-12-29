
package com.restaurant.renderer;

import com.restaurant.model.Circle;
import com.restaurant.model.Rectangle;
import com.restaurant.model.Shape;
import com.restaurant.model.Point;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;

public class MasaTextHandler {

    public void draw(
            GraphicsContext gc,
            Shape masa,
            RestaurantTransform transform) {

        if (masa == null || masa.getNume() == null
                || masa.getNume().isBlank()) {
            return;
        }

        double centruX;
        double centruY;
        double latimeDisponibila;
        double inaltimeDisponibila;

        if (masa instanceof Circle cerc) {

            Point centru = transform.metersToPixels(
                    cerc.getX(),
                    cerc.getY()
            );

            double raza = transform.metersToPixelsDistance(
                    cerc.getRadius()
            );

            centruX = centru.getX();
            centruY = centru.getY();

            latimeDisponibila = raza * 1.5;
            inaltimeDisponibila = raza * 1.5;

        } else if (masa instanceof Rectangle dreptunghi) {

            Point colt1 = transform.metersToPixels(
                    dreptunghi.getXMin(),
                    dreptunghi.getYMin()
            );

            Point colt2 = transform.metersToPixels(
                    dreptunghi.getXMax(),
                    dreptunghi.getYMax()
            );

            centruX = (colt1.getX() + colt2.getX()) / 2;
            centruY = (colt1.getY() + colt2.getY()) / 2;

            latimeDisponibila =
                    Math.abs(colt2.getX() - colt1.getX()) * 0.85;

            inaltimeDisponibila =
                    Math.abs(colt2.getY() - colt1.getY()) * 0.65;

        } else {
            return;
        }

        double fontSize = Math.min(
                inaltimeDisponibila * 0.6,
                latimeDisponibila / masa.getNume().length() * 1.2
        );

        fontSize = Math.max(1, fontSize);

        gc.save();

        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(fontSize));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);

        gc.fillText(
                masa.getNume(),
                centruX,
                centruY,
                latimeDisponibila
        );

        gc.restore();
    }
}
