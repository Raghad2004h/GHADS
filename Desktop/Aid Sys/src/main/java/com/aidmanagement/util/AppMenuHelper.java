package com.aidmanagement.util;

import com.aidmanagement.config.ApplicationSettings;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

public final class AppMenuHelper {

  private AppMenuHelper() {}

  public static void attachMenuBar(MenuBar menuBar, Stage stage) {
    if (menuBar == null || stage == null) {
      return;
    }
    menuBar.getMenus().clear();

    Menu fileMenu = new Menu("File");
    MenuItem exitItem = new MenuItem("Exit");
    exitItem.setGraphic(createIcon("/icons/exit.png"));
    exitItem.setOnAction(e -> stage.close());
    fileMenu.getItems().add(exitItem);

    Menu formatMenu = new Menu("Format");
    Menu fontSizeMenu = new Menu("Font Size");
    for (double size : new double[] {12, 14, 16, 18, 20}) {
      MenuItem item = new MenuItem(String.valueOf((int) size));
      double fontSize = size;
      item.setOnAction(e -> {
        ApplicationSettings.getInstance().setFontSize(fontSize);
        ApplicationSettings.getInstance().applyToScene(stage.getScene());
      });
      fontSizeMenu.getItems().add(item);
    }

    Menu fontFamilyMenu = new Menu("Font Family");
    for (String family : new String[] {"System", "Arial", "Verdana", "Times New Roman", "Courier New"}) {
      MenuItem item = new MenuItem(family);
      item.setOnAction(e -> {
        ApplicationSettings.getInstance().setFontFamily(family);
        ApplicationSettings.getInstance().applyToScene(stage.getScene());
      });
      fontFamilyMenu.getItems().add(item);
    }

    MenuItem backgroundItem = new MenuItem("Background Color");
    backgroundItem.setOnAction(e -> {
      ApplicationSettings settings = ApplicationSettings.getInstance();
      settings.setDarkTheme(!settings.isDarkTheme());
      settings.applyToScene(stage.getScene());
    });

    formatMenu.getItems().addAll(fontSizeMenu, fontFamilyMenu, backgroundItem);

    Menu helpMenu = new Menu("Help");
    MenuItem aboutItem = new MenuItem("About App");
    aboutItem.setGraphic(createIcon("/icons/info.png"));
    aboutItem.setOnAction(e -> DialogUtil.showAbout(stage));
    helpMenu.getItems().add(aboutItem);

    menuBar.getMenus().addAll(fileMenu, formatMenu, helpMenu);
  }

  private static ImageView createIcon(String path) {
    try {
      Image image = new Image(AppMenuHelper.class.getResourceAsStream(path), 16, 16, true, true);
      return new ImageView(image);
    } catch (Exception e) {
      return null;
    }
  }
}
