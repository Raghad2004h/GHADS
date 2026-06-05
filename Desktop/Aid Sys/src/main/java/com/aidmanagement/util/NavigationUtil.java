package com.aidmanagement.util;

import com.aidmanagement.config.ApplicationSettings;
import com.aidmanagement.controller.BaseController;
import com.aidmanagement.model.SessionManager;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class NavigationUtil {

  private NavigationUtil() {}

  public static void navigate(Stage stage, String fxmlPath, String title) {
    try {
      FXMLLoader loader = new FXMLLoader(NavigationUtil.class.getResource(fxmlPath));
      Parent root = loader.load();
      Object controller = loader.getController();
      if (controller instanceof BaseController baseController) {
        baseController.setPrimaryStage(stage);
        baseController.initMenuAfterStageSet();
      }

      Scene scene = new Scene(root, stage.getWidth() > 0 ? stage.getWidth() : 1000, stage.getHeight() > 0 ? stage.getHeight() : 700);
      scene.getStylesheets().add(NavigationUtil.class.getResource("/css/application.css").toExternalForm());
      ApplicationSettings.getInstance().applyToScene(scene);
      stage.setScene(scene);
      stage.setTitle(title);
      stage.centerOnScreen();
    } catch (Exception e) {
      DialogUtil.showError("Failed to load screen: " + e.getMessage());
    }
  }

  public static void logout(Stage stage) {
    SessionManager.getInstance().clear();
    navigate(stage, "/fxml/login.fxml", "Aid Management System - Login");
  }
}
