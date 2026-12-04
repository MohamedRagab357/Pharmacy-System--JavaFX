package sample.controller;

import javafx.geometry.Insets;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.collections.ObservableList;
import sample.model.Medicine;
import sample.service.MedicineService;
import sample.view.MedicineView;

import java.util.Locale;

public class SalesHandler {

    private final MedicineView view;
    private final ObservableList<Medicine> medicines;
    private final MedicineService service;

    public SalesHandler(MedicineView view, ObservableList<Medicine> medicines, MedicineService service) {
        this.view = view;
        this.medicines = medicines;
        this.service = service;
    }

    public void showSalesScreen() {
        VBox salesScreen = new VBox(15);
        salesScreen.setPadding(new Insets(30));
        salesScreen.getChildren().addAll(
                new Label("Sales"),
                new Label("Select an in-stock medicine and enter the quantity to sell.")
        );

        ComboBox<Medicine> medicineChoice = new ComboBox<>();
        for (Medicine medicine : medicines) {
            if (medicine.getQuantity() > 0) {
                medicineChoice.getItems().add(medicine);
            }
        }
        medicineChoice.setPromptText("Select a medicine");
        medicineChoice.setMaxWidth(Double.MAX_VALUE);
        medicineChoice.setCellFactory(list -> new ListCell<Medicine>() {
            @Override
            protected void updateItem(Medicine medicine, boolean empty) {
                super.updateItem(medicine, empty);
                setText(empty || medicine == null ? null : formatMedicine(medicine));
            }
        });
        medicineChoice.setButtonCell(new ListCell<Medicine>() {
            @Override
            protected void updateItem(Medicine medicine, boolean empty) {
                super.updateItem(medicine, empty);
                setText(empty || medicine == null ? null : formatMedicine(medicine));
            }
        });

        TextField quantityField = new TextField();
        quantityField.setPromptText("Quantity to sell");
        quantityField.setMaxWidth(250);

        Label totalLabel = new Label("Total: 0.00");
        Button calculateButton = new Button("Calculate Total");
        Button confirmButton = new Button("Complete Sale");
        HBox buttons = new HBox(10, calculateButton, confirmButton);

        ToggleGroup saleModeGroup = new ToggleGroup();
        RadioButton withoutSynchronization =
                new RadioButton("Without Synchronization");
        RadioButton withSynchronization =
                new RadioButton("With Synchronization");
        withoutSynchronization.setToggleGroup(saleModeGroup);
        withSynchronization.setToggleGroup(saleModeGroup);
        if (service.isSynchronizationEnabled()) {
            withSynchronization.setSelected(true);
        } else {
            withoutSynchronization.setSelected(true);
        }
        saleModeGroup.selectedToggleProperty().addListener(
                (observable, previousSelection, selectedMode) -> {
                    if (selectedMode == withSynchronization) {
                        service.setSynchronizationEnabled(true);
                    } else if (selectedMode == withoutSynchronization) {
                        service.setSynchronizationEnabled(false);
                    }
                });

        VBox saleModeSection = new VBox(
                8,
                new Label("Sale Mode"),
                new HBox(12, withoutSynchronization, withSynchronization)
        );

        calculateButton.setOnAction(event -> {
            Integer quantity = getSaleQuantity(medicineChoice, quantityField);
            if (quantity != null) {
                double total = medicineChoice.getValue().getPrice() * quantity;
                totalLabel.setText("Total: " + String.format(Locale.ROOT, "%.2f", total));
            }
        });

        confirmButton.setOnAction(event -> {
            Medicine selectedMedicine = medicineChoice.getValue();
            Integer quantity = getSaleQuantity(medicineChoice, quantityField);
            if (quantity == null) {
                return;
            }

            Task<Medicine> saleTask = new Task<Medicine>() {
                @Override
                protected Medicine call() throws Exception {
                    return service.sellMedicine(
                            selectedMedicine.getName(),
                            quantity);
                }
            };

            saleTask.setOnSucceeded(workerEvent ->
                    Platform.runLater(() -> {
                        Medicine updatedMedicine = saleTask.getValue();
                        int currentIndex = medicines.indexOf(selectedMedicine);
                        if (currentIndex >= 0) {
                            medicines.set(currentIndex, updatedMedicine);
                        }

                        double total =
                                selectedMedicine.getPrice() * quantity;
                        showAlert(
                                Alert.AlertType.INFORMATION,
                                "Sale Complete",
                                "Sale confirmed. Total: "
                                        + String.format(Locale.ROOT, "%.2f", total)
                        );
                        showSalesScreen();
                    }));

            saleTask.setOnFailed(workerEvent ->
                    Platform.runLater(() -> {
                        Throwable failure = saleTask.getException();
                        showAlert(
                                Alert.AlertType.ERROR,
                                "Sale Failed",
                                failure == null
                                        ? "The sale could not be completed."
                                        : failure.getMessage()
                        );
                    }));

            Thread saleThread = new Thread(saleTask);
            saleThread.setDaemon(true);
            saleThread.start();
        });

        salesScreen.getChildren().addAll(
                new Label("Medicine"),
                medicineChoice,
                new Label("Quantity"),
                quantityField,
                totalLabel,
                saleModeSection,
                buttons
        );

        view.setCenter(salesScreen);
    }

    private Integer getSaleQuantity(ComboBox<Medicine> medicineChoice, TextField quantityField) {
        Medicine selectedMedicine = medicineChoice.getValue();
        if (selectedMedicine == null) {
            showAlert(Alert.AlertType.ERROR, "Invalid Sale", "Please select a medicine.");
            return null;
        }

        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            if (quantity <= 0) {
                showAlert(Alert.AlertType.ERROR, "Invalid Sale", "Quantity must be greater than zero.");
                return null;
            }
            if (quantity > selectedMedicine.getQuantity()) {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Insufficient Stock",
                        "Only " + selectedMedicine.getQuantity() + " units are available."
                );
                return null;
            }
            return quantity;
        } catch (NumberFormatException exception) {
            showAlert(Alert.AlertType.ERROR, "Invalid Sale", "Enter a whole number for the quantity.");
            return null;
        }
    }

    private String formatMedicine(Medicine medicine) {
        return medicine.getName()
                + " - "
                + String.format(Locale.ROOT, "%.2f", medicine.getPrice())
                + " - Stock: "
                + medicine.getQuantity();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}