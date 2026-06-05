package com.aidmanagement.controller;

import com.aidmanagement.dao.AidDistributionDao;
import com.aidmanagement.dao.OrganizationDao;
import com.aidmanagement.model.AidDistribution;
import com.aidmanagement.model.Organization;
import com.aidmanagement.util.DialogUtil;
import com.aidmanagement.util.NavigationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.format.DateTimeFormatter;

public class AdminAidDistributionController extends BaseController {

  @FXML private TableView<AidDistribution> table;
  @FXML private TableColumn<AidDistribution, Integer> colId;
  @FXML private TableColumn<AidDistribution, String> colFamily;
  @FXML private TableColumn<AidDistribution, String> colOrg;
  @FXML private TableColumn<AidDistribution, String> colCoordinator;
  @FXML private TableColumn<AidDistribution, String> colDate;
  @FXML private ComboBox<Organization> orgFilterCombo;

  private final AidDistributionDao aidDistributionDao = new AidDistributionDao();
  private final OrganizationDao organizationDao = new OrganizationDao();
  private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;

  @FXML
  public void initialize() {
    colId.setCellValueFactory(new PropertyValueFactory<>("distributionId"));
    colFamily.setCellValueFactory(new PropertyValueFactory<>("householdName"));
    colOrg.setCellValueFactory(new PropertyValueFactory<>("organizationName"));
    colCoordinator.setCellValueFactory(new PropertyValueFactory<>("coordinatorName"));
    colDate.setCellValueFactory(
        cell ->
            new SimpleStringProperty(
                cell.getValue().getDistributionDate() != null
                    ? cell.getValue().getDistributionDate().format(formatter)
                    : ""));
    loadOrganizations();
    loadAll();
  }

  private void loadOrganizations() {
    try {
      orgFilterCombo.setItems(FXCollections.observableArrayList(organizationDao.findAll()));
    } catch (Exception e) {
      DialogUtil.showError("Failed to load organizations: " + e.getMessage());
    }
  }

  @FXML
  private void handleSearch() {
    Organization selected = orgFilterCombo.getValue();
    if (selected == null) {
      DialogUtil.showError("Select an organization to filter.");
      return;
    }
    try {
      table.setItems(
          FXCollections.observableArrayList(
              aidDistributionDao.findByOrganization(selected.getOrgId())));
    } catch (Exception e) {
      DialogUtil.showError("Search failed: " + e.getMessage());
    }
  }

  @FXML
  private void handleShowAll() {
    loadAll();
  }

  private void loadAll() {
    try {
      table.setItems(FXCollections.observableArrayList(aidDistributionDao.findAllWithDetails()));
    } catch (Exception e) {
      DialogUtil.showError("Failed to load distributions: " + e.getMessage());
    }
  }

  @FXML
  private void goBack() {
    NavigationUtil.navigate(primaryStage, "/fxml/admin_dashboard.fxml", "Admin Dashboard");
  }
}
