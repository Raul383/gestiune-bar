
package com.restaurant.handler;

import com.restaurant.model.Circle;
import com.restaurant.model.HartaRestaurant;
import com.restaurant.model.Rectangle;
import com.restaurant.model.Shape;

import javafx.scene.control.Slider;
import javafx.scene.layout.VBox;

//clasa scrisa in 28 Nov Big 26
public class ObjectsResizeHandler {

    private final HartaRestaurant hartaRestaurant;
    private final Runnable onResize;

    private Shape elementSelectat;

    private Slider sliderRaza;
    private Slider sliderLungime;
    private Slider sliderLatime;

    private boolean actualizareSlidere = false;

    private boolean resizeEnabled = true;

    public ObjectsResizeHandler(
            HartaRestaurant hartaRestaurant,
            Runnable onResize) {

        this.hartaRestaurant = hartaRestaurant;
        this.onResize = onResize;
    }

    // Configureaza sliderele si listener-ele lor
    public void configure(
            Slider sliderRaza,
            Slider sliderLungime,
            Slider sliderLatime) {

        this.sliderRaza = sliderRaza;
        this.sliderLungime = sliderLungime;
        this.sliderLatime = sliderLatime;

        configureazaListenerRaza();
        configureazaListenerLungime();
        configureazaListenerLatime();
    }

    // Actualizeaza sliderele in functie de elementul selectat
    public void setElementSelectat(Shape elementSelectat) {

        this.elementSelectat = elementSelectat;

        actualizareSlidere = true;

        try {
            if (elementSelectat instanceof Circle cerc) {

                sliderRaza.setValue(cerc.getRadius());

            } else if (elementSelectat instanceof Rectangle dreptunghi) {

                sliderLungime.setValue(dreptunghi.getWidth());
                sliderLatime.setValue(dreptunghi.getLength());
            }

        } finally {
            actualizareSlidere = false;
        }
    }

    public void actualizeazaVizibilitateRedimensionare(Shape element, VBox resizeOptionsPanel, VBox resizeCircleParams, VBox resizeRectangleParams) {
        boolean esteCerc = element instanceof Circle;
        boolean esteDreptunghi = element instanceof Rectangle;

        resizeOptionsPanel.setVisible(esteCerc || esteDreptunghi);
        resizeOptionsPanel.setManaged(esteCerc || esteDreptunghi);

        resizeCircleParams.setVisible(esteCerc);
        resizeCircleParams.setManaged(esteCerc);

        resizeRectangleParams.setVisible(esteDreptunghi);
        resizeRectangleParams.setManaged(esteDreptunghi);
    }

    // Listener pentru raza cercului
    private void configureazaListenerRaza() {

        sliderRaza.valueProperty().addListener(
            (obs, oldValue, newValue) -> {

                if (actualizareSlidere
                        || !(elementSelectat instanceof Circle cerc)) {
                    return;
                }

                Circle cercNou = new Circle(
                    cerc.getX(),
                    cerc.getY(),
                    newValue.doubleValue()
                );

                aplicaRedimensionarea(
                    cerc,
                    cercNou,
                    sliderRaza,
                    oldValue.doubleValue()
                );
            }
        );
    }

    // Listener pentru lungimea dreptunghiului (axa X)
    private void configureazaListenerLungime() {

        sliderLungime.valueProperty().addListener(
            (obs, oldValue, newValue) -> {

                if (actualizareSlidere
                        || !(elementSelectat instanceof Rectangle dreptunghi)) {
                    return;
                }

                redimensioneazaDreptunghi(
                    dreptunghi,
                    newValue.doubleValue(),
                    dreptunghi.getLength(),
                    sliderLungime,
                    oldValue.doubleValue()
                );
            }
        );
    }

    // Listener pentru latimea dreptunghiului (axa Y)
    private void configureazaListenerLatime() {

        sliderLatime.valueProperty().addListener(
            (obs, oldValue, newValue) -> {

                if (actualizareSlidere
                        || !(elementSelectat instanceof Rectangle dreptunghi)) {
                    return;
                }

                redimensioneazaDreptunghi(
                    dreptunghi,
                    dreptunghi.getWidth(),
                    newValue.doubleValue(),
                    sliderLatime,
                    oldValue.doubleValue()
                );
            }
        );
    }

    // Construieste dreptunghiul temporar cu centrul pastrat
    private void redimensioneazaDreptunghi(
            Rectangle dreptunghi,
            double lungimeX,
            double inaltimeY,
            Slider slider,
            double valoareAnterioara) {

        double centruX =
            (dreptunghi.getXMin() + dreptunghi.getXMax()) / 2;

        double centruY =
            (dreptunghi.getYMin() + dreptunghi.getYMax()) / 2;

        Rectangle dreptunghiNou = new Rectangle(
            centruX - lungimeX / 2,
            centruY - inaltimeY / 2,
            centruX + lungimeX / 2,
            centruY + inaltimeY / 2
        );

        aplicaRedimensionarea(
            dreptunghi,
            dreptunghiNou,
            slider,
            valoareAnterioara
        );
    }

    // Valideaza si aplica redimensionarea
    private void aplicaRedimensionarea(
            Shape element,
            Shape formaNoua,
            Slider slider,
            double valoareAnterioara) {

        boolean valid = hartaRestaurant.redimensioneazaElement(
            element,
            formaNoua
        );

        if (valid) {

            onResize.run();

        } else {

            actualizareSlidere = true;

            try {
                slider.setValue(valoareAnterioara);
            } finally {
                actualizareSlidere = false;
            }
        }
    }


    public void setResizeEnabled(boolean enabled) {
        this.resizeEnabled = enabled;
        sliderRaza.setDisable(!enabled);
        sliderLungime.setDisable(!enabled);
        sliderLatime.setDisable(!enabled);
    }
}
