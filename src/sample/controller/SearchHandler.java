package sample.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import sample.model.Medicine;
import sample.view.MedicineView;

import java.util.Locale;

public class SearchHandler {

	private final MedicineView view;
	private final ObservableList<Medicine> medicines;

	public SearchHandler(MedicineView view, ObservableList<Medicine> medicines) {
		this.view = view;
		this.medicines = medicines;
	}

	public void setupLiveSearch() {
		view.getSearchField()
				.textProperty()
				.addListener((observable, oldValue, newValue) -> filterMedicines(newValue));
	}

	public void search() {
		String searchText = view.getSearchField().getText();
		view.showMedicinesScreen();
		filterMedicines(searchText);
	}

	private void filterMedicines(String searchText) {
		String search = searchText.trim().toLowerCase(Locale.ROOT);
		if (search.isEmpty()) {
			view.getMedicineTable().setItems(medicines);
			return;
		}

		ObservableList<Medicine> filtered = FXCollections.observableArrayList();

		for (Medicine medicine : medicines) {
			if (medicine.getName().toLowerCase(Locale.ROOT).contains(search)) {
				filtered.add(medicine);
			}
		}

		view.getMedicineTable().setItems(filtered);
	}
}