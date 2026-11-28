package com.restaurant.utils;

import javafx.scene.control.Slider;
import javafx.scene.control.Label;
import java.util.function.Predicate;

// clasa scrisa in 24 NOV BIG 26
public final class SliderUtils {
    
    // constructor scris in 24 NOV BIG 26
    private SliderUtils() {}

    // metoda scrisa in 24 NOV BIG 26
    //adauga listenerele necesare
    public static void bindValueToLabel(
            Slider slider,
            Label label,
            String format) {

        slider.valueProperty().addListener((obs, oldV, newV) ->
            label.setText(String.format(format, newV.doubleValue()))
        );

        // Setăm și valoarea inițială
        label.setText(String.format(format, slider.getValue()));
    }

    public static void addValidatedListener(
        Slider slider,
        Predicate<Double> validator) {

        boolean[] actualizareSlider = {false};

        slider.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (actualizareSlider[0]) {
                return;
            }

            boolean valid = validator.test(newValue.doubleValue());

            if (!valid) {
                actualizareSlider[0] = true;

                try {
                    slider.setValue(oldValue.doubleValue());
                } finally {
                    actualizareSlider[0] = false;
                }
            }
        });
    }
}