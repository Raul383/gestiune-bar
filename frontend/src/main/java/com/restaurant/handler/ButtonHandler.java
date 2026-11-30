package com.restaurant.handler;

import com.restaurant.utils.ButtonUtils;

import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;

import javafx.application.Platform;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.ToggleButton;
import com.restaurant.handler.ObjectsResizeHandler;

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

        ButtonUtils.bindToggleButton(
                button,
                "Mutare activată",
                "Mutare blocată",
                () -> {
                    CanvasMouseHandler.getInstance().setMoveEnabled(false);
                    infoLabel.setText("Mutarea este activată.");
                },
                () -> {
                    CanvasMouseHandler.getInstance().setMoveEnabled(true);
                    infoLabel.setText("Mutarea este blocată.");
                }
        );
    }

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
}