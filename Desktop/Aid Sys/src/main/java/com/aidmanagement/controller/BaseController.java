package com.aidmanagement.controller;

import com.aidmanagement.util.AppMenuHelper;
import javafx.fxml.FXML;
import javafx.scene.control.MenuBar;
import javafx.stage.Stage;

public abstract class BaseController {

  @FXML protected MenuBar menuBar;

  protected Stage primaryStage;

  public void setPrimaryStage(Stage primaryStage) {
    this.primaryStage = primaryStage;
  }

  @FXML
  protected void initializeMenu() {
    if (menuBar != null && primaryStage != null) {
            AppMenuHelper.attachMenuBar(menuBar, primaryStage);
        }
    }

    public void initMenuAfterStageSet() {
        AppMenuHelper.attachMenuBar(menuBar, primaryStage);
    }
}
