package com.restaurant.handler;

import com.restaurant.utils.ButtonUtils;

import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;


public class ButtonHandler {

    public static void configureDrawingLock(
            ToggleButton btnLockDrawing,
            ToggleButton btnCircle,
            ToggleButton btnRectangle,
            Slider sliderRaza,
            Slider sliderLungime,
            Slider sliderLatime,
            Label infoLabel) {

        ButtonUtils.bindToggleButton(
            btnLockDrawing,
            "🔒",
            "🔓",
            () -> {
                btnCircle.setDisable(true);
                btnRectangle.setDisable(true);
                sliderRaza.setDisable(true);
                sliderLungime.setDisable(true);
                sliderLatime.setDisable(true);
                infoLabel.setText("Desenatul este dezactivat");
            },
            () -> {
                btnCircle.setDisable(false);
                btnRectangle.setDisable(false);
                sliderRaza.setDisable(false);
                sliderLungime.setDisable(false);
                sliderLatime.setDisable(false);
                infoLabel.setText("Desenatul este activat");
            }
        );
    }


    public static void configureMoveLock(
            ToggleButton button,
            Label infoLabel) {

        button.setSelected(true);

        ButtonUtils.bindToggleButton(
                button,
                "🔒",
                "🔓",
                () -> {
                    CanvasMouseHandler.getInstance().setMoveEnabled(false);
                    infoLabel.setText("Mutarea este blocată.");
                },
                () -> {
                    CanvasMouseHandler.getInstance().setMoveEnabled(true);
                    infoLabel.setText("Mutarea este activată.");
                }
        );

        CanvasMouseHandler.getInstance().setMoveEnabled(false);
    }
/*
    public static void configureResizeLock(
            ToggleButton button,
            Label infoLabel,
            ObjectsResizeHandler resizeHandler) {

        
        ButtonUtils.bindToggleButton(
            button,
            "🔒",
            "🔓",
            () -> {
                resizeHandler.setResizeEnabled(false);
                infoLabel.setText("Redimensionarea este blocată.");
            },
            () -> {
                resizeHandler.setResizeEnabled(true);
                infoLabel.setText("Redimensionarea este activată.");
            }
        );
    }
*/
    public static void configureResizeLock(
        ToggleButton button,
        Label infoLabel,
        ObjectsResizeHandler resizeHandler) {

        button.setSelected(true);

        ButtonUtils.bindToggleButton(
                button,
                "🔒",
                "🔓",
                () -> {
                    resizeHandler.setResizeEnabled(false);
                    infoLabel.setText("Redimensionarea este blocată.");
                },
                () -> {
                    resizeHandler.setResizeEnabled(true);
                    infoLabel.setText("Redimensionarea este activată.");
                }
        );

        resizeHandler.setResizeEnabled(false);
    }
}