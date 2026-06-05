package com.aidmanagement.controller;

import com.aidmanagement.dao.UserDao;
import com.aidmanagement.model.SessionManager;
import com.aidmanagement.model.User;
import com.aidmanagement.util.DialogUtil;
import com.aidmanagement.util.NavigationUtil;
import com.aidmanagement.util.ValidationUtil;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;

public class ChangePasswordController extends BaseController {

  @FXML private PasswordField oldPasswordField;
  @FXML private PasswordField newPasswordField;
  @FXML private PasswordField confirmPasswordField;

  private final UserDao userDao = new UserDao();

  @FXML
  private void handleUpdate() {
    if (ValidationUtil.isBlank(oldPasswordField)
        || ValidationUtil.isBlank(newPasswordField)
        || ValidationUtil.isBlank(confirmPasswordField)) {
      DialogUtil.showError("All password fields are required.");
      return;
    }
    if (!ValidationUtil.isValidPassword(newPasswordField.getText())) {
      DialogUtil.showError("New password must be at least 8 characters.");
      return;
    }
    if (!newPasswordField.getText().equals(confirmPasswordField.getText())) {
      DialogUtil.showError("New password and confirmation do not match.");
      return;
    }

    User current = SessionManager.getInstance().getCurrentUser();
    if (!current.getPassword().equals(oldPasswordField.getText())) {
      DialogUtil.showError("Old password is incorrect.");
      return;
    }

    try {
      if (userDao.updatePassword(current.getUserId(), newPasswordField.getText())) {
        current.setPassword(newPasswordField.getText());
        DialogUtil.showSuccess("Password updated successfully.");
        handleReset();
      } else {
        DialogUtil.showFailure("Failed to update password.");
      }
    } catch (Exception e) {
      DialogUtil.showError("Error: " + e.getMessage());
    }
  }

  @FXML
  private void handleReset() {
    oldPasswordField.clear();
    newPasswordField.clear();
    confirmPasswordField.clear();
  }

  @FXML
  private void goBack() {
    User user = SessionManager.getInstance().getCurrentUser();
    if (user.isAdmin()) {
      NavigationUtil.navigate(primaryStage, "/fxml/admin_dashboard.fxml", "Admin Dashboard");
    } else {
      NavigationUtil.navigate(
          primaryStage, "/fxml/coordinator_dashboard.fxml", "Coordinator Dashboard");
    }
  }
}
