package com.restaurant.utils;

import javafx.scene.control.ButtonBase;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

// clasa scrisa in 24 NOV BIG 26
public final class ButtonUtils {

    // constructor scris in 24 NOV BIG 26
    private ButtonUtils() {
        // Prevent instantiation
    }

    // metoda scrisa in 24 NOV BIG 26
    // face butoanele sa fie patrate
    public static void makeSquare(ButtonBase... buttons) {
        for (ButtonBase button : buttons) {
            button.prefHeightProperty()
                  .bind(button.widthProperty());
        }
    }

    // metoda scrisa in 24 NOV BIG 26
    // adauga butoane la toggle group 
    public static void addToToggleGroup(
        ToggleGroup group,
        Toggle defaultButton,
        Toggle... buttons) {

        for (Toggle button : buttons) {
            button.setToggleGroup(group);
        }

        if (defaultButton != null) {
            defaultButton.setSelected(true);
        }
    }
    
    // metoda scrisa in 28 NOV BIG 26
    public static void bindFontSizeToWidth(double factor, ButtonBase... buttons) {
        for (ButtonBase button : buttons) {
            button.styleProperty().bind(
                javafx.beans.binding.Bindings.concat(
                    "-fx-font-size: ",
                    button.widthProperty().multiply(factor),
                    "px;"
                )
            );
        }
    }

    // metoda 29 NOV BIG 26
    // metoda care va putea crea buton cu proprietati
    public static void bindToggleButton(
            ToggleButton button,
            String selectedText,
            String unselectedText,
            Runnable onSelected,
            Runnable onUnselected) {

        button.setOnAction(event -> {
            boolean selected = button.isSelected();

            button.setText(selected ? selectedText : unselectedText);

            if (selected) {
                if (onSelected != null) {
                    onSelected.run();
                }
            } else {
                if (onUnselected != null) {
                    onUnselected.run();
                }
            }
        });
    }
}
