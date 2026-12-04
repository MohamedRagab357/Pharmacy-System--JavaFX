package sample.service;

import sample.model.Medicine;

import java.util.ArrayList;
import java.util.List;

public class MedicineService {

    private final List<Medicine> medicines =
            new ArrayList<>();
    private final Object inventoryLock = new Object();
    private volatile boolean synchronizationEnabled;

    public boolean isSynchronizationEnabled() {
        return synchronizationEnabled;
    }

    public void setSynchronizationEnabled(boolean synchronizationEnabled) {
        this.synchronizationEnabled = synchronizationEnabled;
    }

    public List<Medicine> loadMedicines() {
        synchronized (inventoryLock) {
            return new ArrayList<>(medicines);
        }
    }

    public void addMedicine(Medicine medicine) {
        if (synchronizationEnabled) {
            synchronized (inventoryLock) {
                addMedicineWithoutSynchronization(medicine);
            }
        } else {
            addMedicineWithoutSynchronization(medicine);
        }
    }

    private void addMedicineWithoutSynchronization(Medicine medicine) {
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine cannot be null.");
        }
        for (Medicine existing : medicines) {
            if (existing.getName().equalsIgnoreCase(medicine.getName())) {
                throw new IllegalArgumentException(
                        "A medicine with this name already exists.");
            }
        }
        medicines.add(medicine);
    }

    public void updateMedicine(
            Medicine oldMedicine,
            Medicine updatedMedicine) {
        if (synchronizationEnabled) {
            synchronized (inventoryLock) {
                updateMedicineWithoutSynchronization(
                        oldMedicine,
                        updatedMedicine);
            }
        } else {
            updateMedicineWithoutSynchronization(oldMedicine, updatedMedicine);
        }
    }

    private void updateMedicineWithoutSynchronization(
            Medicine oldMedicine,
            Medicine updatedMedicine) {
        if (oldMedicine == null || updatedMedicine == null) {
            throw new IllegalArgumentException("Medicines cannot be null.");
        }

        for (int i = 0; i < medicines.size(); i++) {
            if (medicines.get(i).getName()
                    .equalsIgnoreCase(oldMedicine.getName())) {
                for (int j = 0; j < medicines.size(); j++) {
                    if (j != i && medicines.get(j).getName()
                            .equalsIgnoreCase(updatedMedicine.getName())) {
                        throw new IllegalArgumentException(
                                "A medicine with this name already exists.");
                    }
                }
                medicines.set(i, updatedMedicine);
                return;
            }
        }
        throw new IllegalArgumentException(
                "The selected medicine no longer exists.");
    }

    public Medicine sellMedicine(
            String medicineName,
            int quantity) {
        if (synchronizationEnabled) {
            synchronized (inventoryLock) {
                return sellMedicineWithoutSynchronization(
                        medicineName,
                        quantity);
            }
        }
        return sellMedicineWithoutSynchronization(medicineName, quantity);
    }

    private Medicine sellMedicineWithoutSynchronization(
            String medicineName,
            int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        for (int i = 0; i < medicines.size(); i++) {
            Medicine medicine = medicines.get(i);
            if (medicine.getName().equalsIgnoreCase(medicineName)) {
                if (quantity > medicine.getQuantity()) {
                    throw new IllegalArgumentException(
                            "Only " + medicine.getQuantity()
                                    + " units are available.");
                }
                Medicine updated = new Medicine(
                        medicine.getName(),
                        medicine.getPrice(),
                        medicine.getQuantity() - quantity);
                medicines.set(i, updated);
                return updated;
            }
        }
        throw new IllegalArgumentException(
                "The selected medicine no longer exists.");
    }
}
