package sample.controller;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.collections.ObservableList;
import sample.model.Medicine;
import sample.view.MedicineView;

public class HomeHandler {

    private final MedicineView view;
    private final ObservableList<Medicine> medicines;

    public HomeHandler(MedicineView view, ObservableList<Medicine> medicines) {
        this.view = view;
        this.medicines = medicines;
    }

    public void showHomeScreen() {
        int available = 0;
        int outOfStock = 0;
        int lowStock = 0;

        for (Medicine medicine : medicines) {
            int quantity = medicine.getQuantity();
            if (quantity > 0) {
                available++;
                if (quantity <= 10) {
                    lowStock++;
                }
            } else if (quantity == 0) {
                outOfStock++;
            }
        }

        VBox homeScreen = new VBox(15);
        homeScreen.setPadding(new Insets(30));
        homeScreen.getChildren().add(new Label("Dashboard"));

        HBox statistics = new HBox(15);
        VBox totalCard = view.createSummaryCard("Total Medicines", String.valueOf(medicines.size()));
        VBox availableCard = view.createSummaryCard("Available Medicines", String.valueOf(available));
        VBox outOfStockCard = view.createSummaryCard("Out of Stock Medicines", String.valueOf(outOfStock));
        VBox lowStockCard = view.createSummaryCard("Low Stock Medicines", String.valueOf(lowStock));

        HBox.setHgrow(totalCard, Priority.ALWAYS);
        HBox.setHgrow(availableCard, Priority.ALWAYS);
        HBox.setHgrow(outOfStockCard, Priority.ALWAYS);
        HBox.setHgrow(lowStockCard, Priority.ALWAYS);
        statistics.getChildren().addAll(totalCard, availableCard, outOfStockCard, lowStockCard);

        homeScreen.getChildren().add(statistics);

        view.setCenter(homeScreen);
    }
}