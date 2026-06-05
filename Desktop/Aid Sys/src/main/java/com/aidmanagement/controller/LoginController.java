package com.aidmanagement.controller;

import com.aidmanagement.config.ApplicationSettings;
import com.aidmanagement.dao.UserDao;
import com.aidmanagement.model.SessionManager;
import com.aidmanagement.model.User;
import com.aidmanagement.util.DialogUtil;
import com.aidmanagement.util.NavigationUtil;
import com.aidmanagement.util.ValidationUtil;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController extends BaseController {

  @FXML private TextField usernameField;
  @FXML private PasswordField passwordField;

  private final UserDao userDao = new UserDao();

  @Override
  public void setPrimaryStage(Stage primaryStage) {
    super.setPrimaryStage(primaryStage);
    initMenuAfterStageSet();
    ApplicationSettings.getInstance().applyToScene(primaryStage.getScene());
  }

  @FXML
  private void handleLogin() {
    if (ValidationUtil.isBlank(usernameField) || ValidationUtil.isBlank(passwordField)) {
      DialogUtil.showError("Username and password are required.");
      return;
    }

    try {
      User user =
          userDao
              .authenticate(usernameField.getText().trim(), passwordField.getText())
              .orElse(null);
      if (user == null) {
        DialogUtil.showError("Invalid username or password.");
        return;
      }

      SessionManager.getInstance().setCurrentUser(user);
      DialogUtil.showSuccess("Login successful.");

      if (user.isAdmin()) {
        NavigationUtil.navigate(primaryStage, "/fxml/admin_dashboard.fxml", "Admin Dashboard");
      } else if (user.isCoordinator()) {
        NavigationUtil.navigate(
            primaryStage, "/fxml/coordinator_dashboard.fxml", "Coordinator Dashboard");
      }
    } catch (Exception e) {
      DialogUtil.showError("Login failed: " + e.getMessage());
    }
  }

  @FXML
  private void handleReset() {
    usernameField.clear();
    passwordField.clear();
  }
}
