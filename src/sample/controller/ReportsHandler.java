package sample.controller;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.collections.ObservableList;
import sample.model.Medicine;
import sample.view.MedicineView;

public class ReportsHandler {

    private final MedicineView view;
    private final ObservableList<Medicine> medicines;

    public ReportsHandler(MedicineView view, ObservableList<Medicine> medicines) {
        this.view = view;
        this.medicines = medicines;
    }

    public void showReportsScreen() {
        int available = 0;
        int outOfStock = 0;
        int lowStock = 0;
        ListView<String> restockList = new ListView<>();

        for (Medicine medicine : medicines) {
            int quantity = medicine.getQuantity();

            if (quantity == 0) {
                outOfStock++;
            } else {
                available++;
                if (quantity <= 10) {
                    lowStock++;
                }
            }

            if (quantity <= 10) {
                restockList.getItems().add(
                        medicine.getName() + " - Stock: " + quantity
                );
            }
        }

        VBox reportsScreen = new VBox(15);
        reportsScreen.setPadding(new Insets(30));
        reportsScreen.getChildren().addAll(
                new Label("Reports"),
                new Label("Total Medicines: " + medicines.size()),
                new Label("Available Medicines: " + available),
                new Label("Out of Stock Medicines: " + outOfStock),
                new Label("Low Stock Medicines (1-10): " + lowStock),
                new Label("Medicines That Need Restocking"),
                restockList
        );
        VBox.setVgrow(restockList, javafx.scene.layout.Priority.ALWAYS);

        view.setCenter(reportsScreen);
    }
}
