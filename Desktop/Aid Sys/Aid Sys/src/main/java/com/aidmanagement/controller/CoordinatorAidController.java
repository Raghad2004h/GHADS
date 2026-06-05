package com.aidmanagement.controller;

import com.aidmanagement.dao.AidDistributionDao;
import com.aidmanagement.dao.FamilyDao;
import com.aidmanagement.model.AidDistribution;
import com.aidmanagement.model.Family;
import com.aidmanagement.model.SessionManager;
import com.aidmanagement.model.User;
import com.aidmanagement.util.DialogUtil;
import com.aidmanagement.util.NavigationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CoordinatorAidController extends BaseController {

  @FXML private CheckBox highVulnerabilityFirstCheck;
  @FXML private CheckBox notYetServedCheck;
  @FXML private TableView<Family> familyTable;
  @FXML private TableColumn<Family, String> colName;
  @FXML private TableColumn<Family, String> colNationalId;
  @FXML private TableColumn<Family, String> colVulnerability;
  @FXML private DatePicker distributionDatePicker;

  private final FamilyDao familyDao = new FamilyDao();
  private final AidDistributionDao aidDistributionDao = new AidDistributionDao();
  private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;

  @FXML
  public void initialize() {
    colName.setCellValueFactory(new PropertyValueFactory<>("householdName"));
    colNationalId.setCellValueFactory(new PropertyValueFactory<>("nationalId"));
    colVulnerability.setCellValueFactory(new PropertyValueFactory<>("vulnerabilityLevel"));
    distributionDatePicker.setValue(LocalDate.now());
    searchFamilies();
  }

  @FXML
  private void searchFamilies() {
    try {
      boolean highFirst = highVulnerabilityFirstCheck.isSelected();
      boolean notServed = notYetServedCheck.isSelected();
      familyTable.setItems(
          FXCollections.observableArrayList(
              familyDao.searchForCoordinator(highFirst, notServed)));
    } catch (Exception e) {
      DialogUtil.showError("Search failed: " + e.getMessage());
    }
  }

  @FXML
  private void handleRecordDistribution() {
    Family family = familyTable.getSelectionModel().getSelectedItem();
    if (family == null) {
      DialogUtil.showError("Select a family to record aid distribution.");
      return;
    }
    if (distributionDatePicker.getValue() == null) {
      DialogUtil.showError("Distribution date is required.");
      return;
    }

    User coordinator = SessionManager.getInstance().getCurrentUser();
    LocalDate distributionDate = distributionDatePicker.getValue();

    try {
      if (!canDistribute(family, distributionDate)) {
        return;
      }

      AidDistribution distribution = new AidDistribution();
      distribution.setFamilyId(family.getFamilyId());
      distribution.setOrgId(coordinator.getOrgId());
      distribution.setDistributedBy(coordinator.getUserId());
      distribution.setDistributionDate(distributionDate);

      if (aidDistributionDao.insert(distribution)) {
        familyDao.updateLastAidDate(family.getFamilyId(), distributionDate);
        DialogUtil.showSuccess("Aid distribution recorded successfully.");
        distributionDatePicker.setValue(LocalDate.now());
        searchFamilies();
      } else {
        DialogUtil.showFailure("Failed to record aid distribution.");
      }
    } catch (Exception e) {
      DialogUtil.showError("Error: " + e.getMessage());
    }
  }

  private boolean canDistribute(Family family, LocalDate newDistributionDate) throws Exception {
    if ("HIGH".equals(family.getVulnerabilityLevel())) {
      return true;
    }

    var recentOpt = aidDistributionDao.findMostRecentForFamily(family.getFamilyId());
    if (recentOpt.isEmpty()) {
      return true;
    }

    AidDistribution recent = recentOpt.get();
    if (!aidDistributionDao.isWithinLast30Days(recent.getDistributionDate(), newDistributionDate)) {
      return true;
    }

    showRejectionAlert(family, recent);
    return false;
  }

  private void showRejectionAlert(Family family, AidDistribution recent) {
    String message =
        "Distribution rejected.\n\n"
            + "Family: "
            + family.getHouseholdName()
            + "\nVulnerability Level: "
            + family.getVulnerabilityLevel()
            + "\nPrevious Organization: "
            + recent.getOrganizationName()
            + "\nPrevious Aid Date: "
            + recent.getDistributionDate().format(formatter);

    DialogUtil.showError(message);
  }

  @FXML
  private void goBack() {
    NavigationUtil.navigate(
        primaryStage, "/fxml/coordinator_dashboard.fxml", "Coordinator Dashboard");
  }
}
