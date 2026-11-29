package com.restaurant.renderer;

import com.restaurant.model.ScreenContent;
import javafx.scene.control.Label;

public class DashboardRenderer {

    public void render(ScreenContent content, Label titleLabel) {
        titleLabel.setText(content.title());
    }
}
