package com.aidmanagement.config;

import javafx.scene.Scene;

public final class ApplicationSettings {

  private static final ApplicationSettings INSTANCE = new ApplicationSettings();

  private double fontSize = 14;
  private String fontFamily = "System";
  private boolean darkTheme;

  private ApplicationSettings() {}

  public static ApplicationSettings getInstance() {
    return INSTANCE;
  }

  public double getFontSize() {
    return fontSize;
  }

  public void setFontSize(double fontSize) {
    this.fontSize = fontSize;
  }

  public String getFontFamily() {
    return fontFamily;
  }

  public void setFontFamily(String fontFamily) {
    this.fontFamily = fontFamily;
  }

  public boolean isDarkTheme() {
    return darkTheme;
  }

  public void setDarkTheme(boolean darkTheme) {
    this.darkTheme = darkTheme;
  }

  public void applyToScene(Scene scene) {
    if (scene == null) {
      return;
    }
    scene.getRoot().setStyle(
        String.format("-fx-font-size: %.0fpx; -fx-font-family: '%s';", fontSize, fontFamily));
    scene.getStylesheets().removeIf(s -> s.contains("theme-dark") || s.contains("theme-light"));
    String theme = darkTheme ? "/css/theme-dark.css" : "/css/theme-light.css";
    scene.getStylesheets().add(getClass().getResource(theme).toExternalForm());
  }
}
