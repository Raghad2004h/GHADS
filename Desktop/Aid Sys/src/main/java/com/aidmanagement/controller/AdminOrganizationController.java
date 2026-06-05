package com.aidmanagement.controller;

import com.aidmanagement.dao.OrganizationDao;
import com.aidmanagement.model.Organization;
import com.aidmanagement.util.DialogUtil;
import com.aidmanagement.util.NavigationUtil;
import com.aidmanagement.util.ValidationUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class AdminOrganizationController extends BaseController {

  @FXML private TableView<Organization> table;
  @FXML private TableColumn<Organization, Integer> colId;
  @FXML private TableColumn<Organization, String> colName;
  @FXML private TableColumn<Organization, String> colType;
  @FXML private TableColumn<Organization, String> colContact;
  @FXML private TextField nameField;
  @FXML private ComboBox<String> typeCombo;
  @FXML private TextField contactField;

  private final OrganizationDao organizationDao = new OrganizationDao();
  private Organization selected;

  @FXML
  public void initialize() {
    colId.setCellValueFactory(new PropertyValueFactory<>("orgId"));
    colName.setCellValueFactory(new PropertyValueFactory<>("name"));
    colType.setCellValueFactory(new PropertyValueFactory<>("type"));
    colContact.setCellValueFactory(new PropertyValueFactory<>("contactInfo"));
    typeCombo.setItems(FXCollections.observableArrayList("NGO", "UN", "Local"));
    table.getSelectionModel()
        .selectedItemProperty()
        .addListener((obs, old, val) -> {
          selected = val;
          if (val != null) {
            nameField.setText(val.getName());
            typeCombo.setValue(val.getType());
            contactField.setText(val.getContactInfo());
          }
        });
    loadTable();
  }

  private void loadTable() {
    try {
      table.setItems(FXCollections.observableArrayList(organizationDao.findAll()));
    } catch (Exception e) {
      DialogUtil.showError("Failed to load organizations: " + e.getMessage());
    }
  }

  @FXML
  private void handleCreate() {
    if (!validateForm()) {
      return;
    }
    Organization org = buildFromForm();
    try {
      if (organizationDao.insert(org)) {
        DialogUtil.showSuccess("Organization created successfully.");
        handleReset();
        loadTable();
      } else {
        DialogUtil.showFailure("Failed to create organization.");
      }
    } catch (Exception e) {
      DialogUtil.showError("Error: " + e.getMessage());
    }
  }

  @FXML
  private void handleUpdate() {
    if (selected == null) {
      DialogUtil.showError("Select an organization to update.");
      return;
    }
    if (!validateForm()) {
      return;
    }
    Organization org = buildFromForm();
    org.setOrgId(selected.getOrgId());
    try {
      if (organizationDao.update(org)) {
        DialogUtil.showSuccess("Organization updated successfully.");
        handleReset();
        loadTable();
      } else {
        DialogUtil.showFailure("Failed to update organization.");
      }
    } catch (Exception e) {
      DialogUtil.showError("Error: " + e.getMessage());
    }
  }

  @FXML
  private void handleDelete() {
    if (selected == null) {
      DialogUtil.showError("Select an organization to delete.");
      return;
    }
    if (!DialogUtil.confirmDelete("organization '" + selected.getName() + "'")) {
      return;
    }
    try {
      if (organizationDao.delete(selected.getOrgId())) {
        DialogUtil.showSuccess("Organization deleted successfully.");
        handleReset();
        loadTable();
      } else {
        DialogUtil.showFailure("Failed to delete organization.");
      }
    } catch (Exception e) {
      DialogUtil.showError("Error: " + e.getMessage());
    }
  }

  @FXML
  private void handleReset() {
    selected = null;
    table.getSelectionModel().clearSelection();
    nameField.clear();
    typeCombo.getSelectionModel().clearSelection();
    contactField.clear();
  }

  @FXML
  private void goBack() {
    NavigationUtil.navigate(primaryStage, "/fxml/admin_dashboard.fxml", "Admin Dashboard");
  }

  private boolean validateForm() {
    if (ValidationUtil.isBlank(nameField) || typeCombo.getValue() == null || ValidationUtil.isBlank(contactField)) {
      DialogUtil.showError("All fields are required.");
      return false;
    }
    return true;
  }

  private Organization buildFromForm() {
    Organization org = new Organization();
    org.setName(nameField.getText().trim());
    org.setType(typeCombo.getValue());
    org.setContactInfo(contactField.getText().trim());
    return org;
  }
}
