package com.aidmanagement.controller;

import com.aidmanagement.dao.FamilyDao;
import com.aidmanagement.dao.OrganizationDao;
import com.aidmanagement.dao.UserDao;
import com.aidmanagement.util.NavigationUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class AdminDashboardController extends BaseController {

  @FXML private Label lblOrganizations;
  @FXML private Label lblCoordinators;
  @FXML private Label lblFamilies;
  @FXML private Label lblServed;
  @FXML private Label lblNotServed;

  private final OrganizationDao organizationDao = new OrganizationDao();
  private final UserDao userDao = new UserDao();
  private final FamilyDao familyDao = new FamilyDao();

  @FXML
  public void initialize() {
    refreshStats();
  }

  public void refreshStats() {
    try {
      lblOrganizations.setText("Total Organizations: " + organizationDao.countAll());
      lblCoordinators.setText("Total Coordinators: " + userDao.countCoordinators());
      lblFamilies.setText("Total Families Registered: " + familyDao.countAll());
      lblServed.setText("Total Families Served: " + familyDao.countServedGlobally());
      lblNotServed.setText("Total Families Not Yet Served: " + familyDao.countNotServedGlobally());
    } catch (Exception e) {
      lblOrganizations.setText("Error");
    }
  }

  @FXML
  private void openOrganizations() {
    NavigationUtil.navigate(primaryStage, "/fxml/admin_organizations.fxml", "Organization Management");
  }

  @FXML
  private void openUsers() {
    NavigationUtil.navigate(primaryStage, "/fxml/admin_users.fxml", "User Management");
  }

  @FXML
  private void openFamilies() {
    NavigationUtil.navigate(primaryStage, "/fxml/admin_families.fxml", "Family Management");
  }

  @FXML
  private void openAidView() {
    NavigationUtil.navigate(primaryStage, "/fxml/admin_aid_distributions.fxml", "Aid Distributions");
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
