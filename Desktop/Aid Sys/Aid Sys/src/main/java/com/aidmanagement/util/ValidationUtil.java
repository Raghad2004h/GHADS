package com.aidmanagement.util;

import javafx.scene.control.TextInputControl;

public final class ValidationUtil {

  private ValidationUtil() {}

  public static boolean isBlank(String value) {
    return value == null || value.trim().isEmpty();
  }

  public static boolean isBlank(TextInputControl control) {
    return control == null || isBlank(control.getText());
  }

  public static boolean isValidPassword(String password) {
    return password != null && password.length() >= 8;
  }

  public static boolean isValidEmail(String email) {
    return email != null && email.contains("@") && email.contains(".");
  }
}
