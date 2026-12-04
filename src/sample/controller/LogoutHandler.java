package sample.controller;

import javafx.scene.control.Alert;
import sample.view.MedicineView;

public class LogoutHandler {

    private final MedicineView view;

    public LogoutHandler(MedicineView view) {
        this.view = view;
    }

    public void logout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Logout");
        alert.setHeaderText(null);
        alert.setContentText("You have been logged out.");
        alert.showAndWait();

        if (view.getRoot().getScene() != null) {
            view.getRoot()
                    .getScene()
                    .getWindow()
                    .hide();
        }
    }
}