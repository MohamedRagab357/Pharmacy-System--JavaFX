package sample.controller;

import javafx.collections.ObservableList;
import sample.model.Medicine;
import sample.view.MedicineView;

public class MedicinesHandler {

	private final MedicineView view;
	private final ObservableList<Medicine> medicines;

	public MedicinesHandler(MedicineView view, ObservableList<Medicine> medicines) {
		this.view = view;
		this.medicines = medicines;
	}

	public void showMedicinesScreen() {
		view.getSearchField().clear();
		view.getMedicineTable().setItems(medicines);
		view.showMedicinesScreen();
	}
}