package com.aidmanagement.controller;

import com.aidmanagement.dao.FamilyDao;
import com.aidmanagement.model.Family;
import com.aidmanagement.util.DialogUtil;
import com.aidmanagement.util.NavigationUtil;
import com.aidmanagement.util.ValidationUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;

public class AdminFamilyController extends BaseController {

  @FXML private TableView<Family> table;
  @FXML private TableColumn<Family, Integer> colId;
  @FXML private TableColumn<Family, String> colName;
  @FXML private TableColumn<Family, String> colNationalId;
  @FXML private TableColumn<Family, String> colVulnerability;
  @FXML private TableColumn<Family, String> colLocation;
  @FXML private TextField householdNameField;
  @FXML private TextField phoneField;
  @FXML private TextField locationField;
  @FXML private TextField familySizeField;
  @FXML private TextField nationalIdField;
  @FXML private ComboBox<String> vulnerabilityCombo;
  @FXML private DatePicker registrationDatePicker;
  @FXML private DatePicker lastAidDatePicker;

  private final FamilyDao familyDao = new FamilyDao();
  private Family selected;

  @FXML
  public void initialize() {
    colId.setCellValueFactory(new PropertyValueFactory<>("familyId"));
    colName.setCellValueFactory(new PropertyValueFactory<>("householdName"));
    colNationalId.setCellValueFactory(new PropertyValueFactory<>("nationalId"));
    colVulnerability.setCellValueFactory(new PropertyValueFactory<>("vulnerabilityLevel"));
    colLocation.setCellValueFactory(new PropertyValueFactory<>("location"));
    vulnerabilityCombo.setItems(FXCollections.observableArrayList("HIGH", "MEDIUM", "LOW"));
    table.getSelectionModel()
        .selectedItemProperty()
        .addListener((obs, old, val) -> {
          selected = val;
          if (val != null) {
            householdNameField.setText(val.getHouseholdName());
            phoneField.setText(val.getPhone());
            locationField.setText(val.getLocation());
            familySizeField.setText(String.valueOf(val.getFamilySize()));
            nationalIdField.setText(val.getNationalId());
            vulnerabilityCombo.setValue(val.getVulnerabilityLevel());
            registrationDatePicker.setValue(val.getRegistrationDate());
            lastAidDatePicker.setValue(val.getLastAidDate());
          }
        });
    loadTable();
  }

  private void loadTable() {
    try {
      table.setItems(FXCollections.observableArrayList(familyDao.findAll()));
    } catch (Exception e) {
      DialogUtil.showError("Failed to load families: " + e.getMessage());
    }
  }

  @FXML
  private void handleCreate() {
    if (!validateForm(null)) {
      return;
    }
    Family family = buildFromForm();
    try {
      if (familyDao.nationalIdExists(family.getNationalId(), null)) {
        DialogUtil.showError("National ID already exists.");
        return;
      }
      if (familyDao.insert(family)) {
        DialogUtil.showSuccess("Family created successfully.");
        handleReset();
        loadTable();
      } else {
        DialogUtil.showFailure("Failed to create family.");
      }
    } catch (Exception e) {
      DialogUtil.showError("Error: " + e.getMessage());
    }
  }

  @FXML
  private void handleUpdate() {
    if (selected == null) {
      DialogUtil.showError("Select a family to update.");
      return;
    }
    if (!validateForm(selected.getFamilyId())) {
      return;
    }
    Family family = buildFromForm();
    family.setFamilyId(selected.getFamilyId());
    try {
      if (familyDao.nationalIdExists(family.getNationalId(), family.getFamilyId())) {
        DialogUtil.showError("National ID already exists.");
        return;
      }
      if (familyDao.update(family)) {
        DialogUtil.showSuccess("Family updated successfully.");
        handleReset();
        loadTable();
      } else {
        DialogUtil.showFailure("Failed to update family.");
      }
    } catch (Exception e) {
      DialogUtil.showError("Error: " + e.getMessage());
    }
  }

  @FXML
  private void handleDelete() {
    if (selected == null) {
      DialogUtil.showError("Select a family to delete.");
      return;
    }
    if (!DialogUtil.confirmDelete("family '" + selected.getHouseholdName() + "'")) {
      return;
    }
    try {
      if (familyDao.delete(selected.getFamilyId())) {
        DialogUtil.showSuccess("Family deleted successfully.");
        handleReset();
        loadTable();
      } else {
        DialogUtil.showFailure("Failed to delete family.");
      }
    } catch (Exception e) {
      DialogUtil.showError("Error: " + e.getMessage());
    }
  }

  @FXML
  private void handleReset() {
    selected = null;
    table.getSelectionModel().clearSelection();
    householdNameField.clear();
    phoneField.clear();
    locationField.clear();
    familySizeField.clear();
    nationalIdField.clear();
    vulnerabilityCombo.getSelectionModel().clearSelection();
    registrationDatePicker.setValue(null);
    lastAidDatePicker.setValue(null);
  }

  @FXML
  private void goBack() {
    NavigationUtil.navigate(primaryStage, "/fxml/admin_dashboard.fxml", "Admin Dashboard");
  }

  private boolean validateForm(Integer excludeFamilyId) {
    if (ValidationUtil.isBlank(householdNameField)
        || ValidationUtil.isBlank(phoneField)
        || ValidationUtil.isBlank(locationField)
        || ValidationUtil.isBlank(familySizeField)
        || ValidationUtil.isBlank(nationalIdField)
        || vulnerabilityCombo.getValue() == null
        || registrationDatePicker.getValue() == null) {
      DialogUtil.showError("All required fields must be filled. Use DatePicker for dates.");
      return false;
    }
    try {
      int size = Integer.parseInt(familySizeField.getText().trim());
      if (size <= 0) {
        DialogUtil.showError("Family size must be a positive number.");
        return false;
      }
    } catch (NumberFormatException e) {
      DialogUtil.showError("Family size must be a valid number.");
      return false;
    }
    return true;
  }

  private Family buildFromForm() {
    Family family = new Family();
    family.setHouseholdName(householdNameField.getText().trim());
    family.setPhone(phoneField.getText().trim());
    family.setLocation(locationField.getText().trim());
    family.setFamilySize(Integer.parseInt(familySizeField.getText().trim()));
    family.setNationalId(nationalIdField.getText().trim());
    family.setVulnerabilityLevel(vulnerabilityCombo.getValue());
    family.setRegistrationDate(registrationDatePicker.getValue());
    family.setLastAidDate(lastAidDatePicker.getValue());
    return family;
  }
}
