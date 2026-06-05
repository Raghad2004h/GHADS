package com.aidmanagement.controller;

import com.aidmanagement.dao.OrganizationDao;
import com.aidmanagement.dao.UserDao;
import com.aidmanagement.model.Organization;
import com.aidmanagement.model.User;
import com.aidmanagement.util.DialogUtil;
import com.aidmanagement.util.NavigationUtil;
import com.aidmanagement.util.ValidationUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class AdminUserController extends BaseController {

  @FXML private TableView<User> table;
  @FXML private TableColumn<User, Integer> colId;
  @FXML private TableColumn<User, String> colUsername;
  @FXML private TableColumn<User, String> colFullName;
  @FXML private TableColumn<User, String> colEmail;
  @FXML private TableColumn<User, String> colOrg;
  @FXML private TextField usernameField;
  @FXML private PasswordField passwordField;
  @FXML private TextField fullNameField;
  @FXML private TextField emailField;
  @FXML private ComboBox<Organization> orgCombo;

  private final UserDao userDao = new UserDao();
  private final OrganizationDao organizationDao = new OrganizationDao();
  private User selected;

  @FXML
  public void initialize() {
    colId.setCellValueFactory(new PropertyValueFactory<>("userId"));
    colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
    colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
    colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
    colOrg.setCellValueFactory(new PropertyValueFactory<>("organizationName"));
    table.getSelectionModel()
        .selectedItemProperty()
        .addListener((obs, old, val) -> {
          selected = val;
          if (val != null) {
            usernameField.setText(val.getUsername());
            passwordField.setText(val.getPassword());
            fullNameField.setText(val.getFullName());
            emailField.setText(val.getEmail());
            orgCombo.getItems().stream()
                .filter(o -> o.getOrgId() == val.getOrgId())
                .findFirst()
                .ifPresent(orgCombo::setValue);
          }
        });
    loadOrganizations();
    loadTable();
  }

  private void loadOrganizations() {
    try {
      orgCombo.setItems(FXCollections.observableArrayList(organizationDao.findAll()));
    } catch (Exception e) {
      DialogUtil.showError("Failed to load organizations: " + e.getMessage());
    }
  }

  private void loadTable() {
    try {
      table.setItems(FXCollections.observableArrayList(userDao.findAllCoordinators()));
    } catch (Exception e) {
      DialogUtil.showError("Failed to load users: " + e.getMessage());
    }
  }

  @FXML
  private void handleCreate() {
    if (!validateForm(null)) {
      return;
    }
    User user = buildFromForm();
    user.setRole("COORDINATOR");
    try {
      if (userDao.insert(user)) {
        DialogUtil.showSuccess("Coordinator created successfully.");
        handleReset();
        loadTable();
      } else {
        DialogUtil.showFailure("Failed to create coordinator.");
      }
    } catch (Exception e) {
      DialogUtil.showError("Error: " + e.getMessage());
    }
  }

  @FXML
  private void handleUpdate() {
    if (selected == null) {
      DialogUtil.showError("Select a coordinator to update.");
      return;
    }
    if (!validateForm(selected.getUserId())) {
      return;
    }
    User user = buildFromForm();
    user.setUserId(selected.getUserId());
    user.setRole("COORDINATOR");
    try {
      if (userDao.update(user)) {
        DialogUtil.showSuccess("Coordinator updated successfully.");
        handleReset();
        loadTable();
      } else {
        DialogUtil.showFailure("Failed to update coordinator.");
      }
    } catch (Exception e) {
      DialogUtil.showError("Error: " + e.getMessage());
    }
  }

  @FXML
  private void handleDelete() {
    if (selected == null) {
      DialogUtil.showError("Select a coordinator to delete.");
      return;
    }
    if (!DialogUtil.confirmDelete("coordinator '" + selected.getUsername() + "'")) {
      return;
    }
    try {
      if (userDao.delete(selected.getUserId())) {
        DialogUtil.showSuccess("Coordinator deleted successfully.");
        handleReset();
        loadTable();
      } else {
        DialogUtil.showFailure("Failed to delete coordinator.");
      }
    } catch (Exception e) {
      DialogUtil.showError("Error: " + e.getMessage());
    }
  }

  @FXML
  private void handleReset() {
    selected = null;
    table.getSelectionModel().clearSelection();
    usernameField.clear();
    passwordField.clear();
    fullNameField.clear();
    emailField.clear();
    orgCombo.getSelectionModel().clearSelection();
  }

  @FXML
  private void goBack() {
    NavigationUtil.navigate(primaryStage, "/fxml/admin_dashboard.fxml", "Admin Dashboard");
  }

  private boolean validateForm(Integer excludeUserId) {
    if (ValidationUtil.isBlank(usernameField)
        || ValidationUtil.isBlank(passwordField)
        || ValidationUtil.isBlank(fullNameField)
        || ValidationUtil.isBlank(emailField)
        || orgCombo.getValue() == null) {
      DialogUtil.showError("All fields are required.");
      return false;
    }
    if (!ValidationUtil.isValidPassword(passwordField.getText())) {
      DialogUtil.showError("Password must be at least 8 characters.");
      return false;
    }
    if (!ValidationUtil.isValidEmail(emailField.getText().trim())) {
      DialogUtil.showError("Email format is invalid.");
      return false;
    }
    try {
      if (userDao.usernameExists(usernameField.getText().trim(), excludeUserId)) {
        DialogUtil.showError("Username already exists.");
        return false;
      }
      if (userDao.emailExists(emailField.getText().trim(), excludeUserId)) {
        DialogUtil.showError("Email already exists.");
        return false;
      }
    } catch (Exception e) {
      DialogUtil.showError("Validation error: " + e.getMessage());
      return false;
    }
    return true;
  }

  private User buildFromForm() {
    User user = new User();
    user.setUsername(usernameField.getText().trim());
    user.setPassword(passwordField.getText());
    user.setFullName(fullNameField.getText().trim());
    user.setEmail(emailField.getText().trim());
    user.setOrgId(orgCombo.getValue().getOrgId());
    return user;
  }
}
