package com.aidmanagement.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

public final class DialogUtil {

  private DialogUtil() {}

  public static void showError(String message) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle("Error");
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
  }

  public static void showSuccess(String message) {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("Success");
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
  }

  public static void showFailure(String message) {
    Alert alert = new Alert(Alert.AlertType.WARNING);
    alert.setTitle("Failed");
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
  }

  public static boolean confirmDelete(String itemDescription) {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Confirm Delete");
    alert.setHeaderText("Delete confirmation");
    alert.setContentText("Are you sure you want to delete " + itemDescription + "?");
    return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
  }

  public static void showAbout(Stage owner) {
    String os = System.getProperty("os.name") + " " + System.getProperty("os.version");
    String javaVersion = System.getProperty("java.version");
    String content =
        "Aid Management System\n\n"
            + "Developer: Mahmoud Qandeel\n"
            + "Course: Java 3\n\n"
            + "System Information:\n"
            + "OS: " + os + "\n"
            + "Java: " + javaVersion;

    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("About App");
    alert.setHeaderText("About Aid Management System");
    alert.setContentText(content);
    if (owner != null) {
      alert.initOwner(owner);
    }
    try {
      alert.setGraphic(
          new javafx.scene.image.ImageView(
              new javafx.scene.image.Image(DialogUtil.class.getResourceAsStream("/icons/info.png"))));
    } catch (Exception ignored) {
      // icon optional if resource missing
    }
    alert.showAndWait();
  }
}
