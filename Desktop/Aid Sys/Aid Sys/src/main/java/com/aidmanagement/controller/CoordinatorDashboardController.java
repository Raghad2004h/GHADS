package com.aidmanagement.controller;

import com.aidmanagement.dao.FamilyDao;
import com.aidmanagement.model.SessionManager;
import com.aidmanagement.model.User;
import com.aidmanagement.util.NavigationUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class CoordinatorDashboardController extends BaseController {

  @FXML private Label lblTotalFamilies;
  @FXML private Label lblServedByOrg;
  @FXML private Label lblNotServed;

  private final FamilyDao familyDao = new FamilyDao();

  @FXML
  public void initialize() {
    refreshStats();
  }

  public void refreshStats() {
    User user = SessionManager.getInstance().getCurrentUser();
    if (user == null || user.getOrgId() == null) {
      return;
    }
    try {
      lblTotalFamilies.setText("Total Families Registered: " + familyDao.countAll());
      lblServedByOrg.setText(
          "Families Served by Your Organization: " + familyDao.countServedByOrganization(user.getOrgId()));
      lblNotServed.setText("Families Not Yet Served: " + familyDao.countNotServedGlobally());
    } catch (Exception e) {
      lblTotalFamilies.setText("Error");
    }
  }

  @FXML
  private void openProfile() {
    NavigationUtil.navigate(primaryStage, "/fxml/coordinator_profile.fxml", "My Profile");
  }

  @FXML
  private void openFamilies() {
    NavigationUtil.navigate(primaryStage, "/fxml/coordinator_families.fxml", "Register Family");
  }

  @FXML
  private void openAid() {
    NavigationUtil.navigate(primaryStage, "/fxml/coordinator_aid.fxml", "Aid Distribution");
  }

  @FXML
  private void openChangePassword() {
    NavigationUtil.navigate(primaryStage, "/fxml/change_password.fxml", "Change Password");
  }

  @FXML
  private void handleLogout() {
    NavigationUtil.logout(primaryStage);
  }
}
