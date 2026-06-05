package com.aidmanagement.controller;

import com.aidmanagement.dao.FamilyDao;
import com.aidmanagement.model.Family;
import com.aidmanagement.util.DialogUtil;
import com.aidmanagement.util.NavigationUtil;
import com.aidmanagement.util.ValidationUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;

public class CoordinatorFamilyController extends BaseController {

  @FXML private TableView<Family> table;
  @FXML private TableColumn<Family, String> colName;
  @FXML private TableColumn<Family, String> colNationalId;
  @FXML private TextField householdNameField;
  @FXML private TextField phoneField;
  @FXML private TextField locationField;
  @FXML private TextField familySizeField;
  @FXML private TextField nationalIdField;
  @FXML private ComboBox<String> vulnerabilityCombo;
  @FXML private DatePicker registrationDatePicker;

  private final FamilyDao familyDao = new FamilyDao();

  @FXML
  public void initialize() {
    colName.setCellValueFactory(new PropertyValueFactory<>("householdName"));
    colNationalId.setCellValueFactory(new PropertyValueFactory<>("nationalId"));
    vulnerabilityCombo.setItems(FXCollections.observableArrayList("HIGH", "MEDIUM", "LOW"));
    registrationDatePicker.setValue(LocalDate.now());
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
  private void handleRegister() {
    if (ValidationUtil.isBlank(householdNameField)
        || ValidationUtil.isBlank(phoneField)
        || ValidationUtil.isBlank(locationField)
        || ValidationUtil.isBlank(familySizeField)
        || ValidationUtil.isBlank(nationalIdField)
        || vulnerabilityCombo.getValue() == null
        || registrationDatePicker.getValue() == null) {
      DialogUtil.showError("All fields are required. Use DatePicker for registration date.");
      return;
    }
    int familySize;
    try {
      familySize = Integer.parseInt(familySizeField.getText().trim());
      if (familySize <= 0) {
        DialogUtil.showError("Family size must be a positive number.");
        return;
      }
    } catch (NumberFormatException e) {
      DialogUtil.showError("Family size must be a valid number.");
      return;
    }

    String nationalId = nationalIdField.getText().trim();
    try {
      if (familyDao.nationalIdExists(nationalId, null)) {
        DialogUtil.showError("A family with this national ID already exists.");
        return;
      }
      Family family = new Family();
      family.setHouseholdName(householdNameField.getText().trim());
      family.setPhone(phoneField.getText().trim());
      family.setLocation(locationField.getText().trim());
      family.setFamilySize(familySize);
      family.setNationalId(nationalId);
      family.setVulnerabilityLevel(vulnerabilityCombo.getValue());
      family.setRegistrationDate(registrationDatePicker.getValue());

      if (familyDao.insert(family)) {
        DialogUtil.showSuccess("Family registered successfully.");
        handleReset();
        loadTable();
      } else {
        DialogUtil.showFailure("Failed to register family.");
      }
    } catch (Exception e) {
      DialogUtil.showError("Error: " + e.getMessage());
    }
  }

  @FXML
  private void handleReset() {
    householdNameField.clear();
    phoneField.clear();
    locationField.clear();
    familySizeField.clear();
    nationalIdField.clear();
    vulnerabilityCombo.getSelectionModel().clearSelection();
    registrationDatePicker.setValue(LocalDate.now());
  }

  @FXML
  private void goBack() {
    NavigationUtil.navigate(
        primaryStage, "/fxml/coordinator_dashboard.fxml", "Coordinator Dashboard");
  }
}
