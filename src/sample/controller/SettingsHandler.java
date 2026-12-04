package sample.controller;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import sample.view.MedicineView;

public class SettingsHandler {

    private final MedicineView view;

    public SettingsHandler(MedicineView view) {
        this.view = view;
    }

    public void showSettingsScreen() {
        VBox settingsScreen = new VBox(15);
        settingsScreen.setPadding(new Insets(30));
        settingsScreen.getChildren().addAll(
                new Label("Settings"),
                new Label("Application: FCI Pharma Care"),
                new Label("Version: 1.0"),
                new Label("Pharmacy Management System - Week 3")
        );

        view.setCenter(settingsScreen);
    }
}