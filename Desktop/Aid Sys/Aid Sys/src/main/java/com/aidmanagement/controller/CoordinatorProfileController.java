package com.aidmanagement.controller;

import com.aidmanagement.dao.UserDao;
import com.aidmanagement.model.SessionManager;
import com.aidmanagement.model.User;
import com.aidmanagement.util.DialogUtil;
import com.aidmanagement.util.NavigationUtil;
import com.aidmanagement.util.ValidationUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class CoordinatorProfileController extends BaseController {

  @FXML private Label lblUsername;
  @FXML private Label lblRole;
  @FXML private Label lblOrganization;
  @FXML private TextField fullNameField;
  @FXML private TextField emailField;

  private final UserDao userDao = new UserDao();

  @FXML
  public void initialize() {
    loadProfile();
  }

  private void loadProfile() {
    User user = SessionManager.getInstance().getCurrentUser();
    lblUsername.setText(user.getUsername());
    lblRole.setText(user.getRole());
    lblOrganization.setText(user.getOrganizationName() != null ? user.getOrganizationName() : "-");
    fullNameField.setText(user.getFullName());
    emailField.setText(user.getEmail());
  }

  @FXML
  private void handleUpdate() {
    User user = SessionManager.getInstance().getCurrentUser();
    if (ValidationUtil.isBlank(fullNameField) || ValidationUtil.isBlank(emailField)) {
      DialogUtil.showError("Full name and email are required.");
      return;
    }
    if (!ValidationUtil.isValidEmail(emailField.getText().trim())) {
      DialogUtil.showError("Email format is invalid.");
      return;
    }
    try {
      if (userDao.emailExists(emailField.getText().trim(), user.getUserId())) {
        DialogUtil.showError("Email already exists.");
        return;
      }
      user.setFullName(fullNameField.getText().trim());
      user.setEmail(emailField.getText().trim());
      if (userDao.update(user)) {
        DialogUtil.showSuccess("Profile updated successfully.");
        userDao.findById(user.getUserId()).ifPresent(SessionManager.getInstance()::setCurrentUser);
        loadProfile();
      } else {
        DialogUtil.showFailure("Failed to update profile.");
      }
    } catch (Exception e) {
      DialogUtil.showError("Error: " + e.getMessage());
    }
  }

  @FXML
  private void handleReset() {
    loadProfile();
  }

  @FXML
  private void goBack() {
    NavigationUtil.navigate(
        primaryStage, "/fxml/coordinator_dashboard.fxml", "Coordinator Dashboard");
  }
}
