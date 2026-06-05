package com.aidmanagement;

import com.aidmanagement.config.DatabaseConnection;
import com.aidmanagement.controller.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AidManagementApplication extends Application {

  @Override
  public void start(Stage primaryStage) throws Exception {
    DatabaseConnection.getInstance().initializeDatabase();

    FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
    Parent root = loader.load();
    LoginController loginController = loader.getController();
    loginController.setPrimaryStage(primaryStage);

    Scene scene = new Scene(root, 1000, 700);
    scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
    com.aidmanagement.config.ApplicationSettings.getInstance().applyToScene(scene);
    primaryStage.setTitle("Aid Management System");
    primaryStage.setScene(scene);
    primaryStage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
