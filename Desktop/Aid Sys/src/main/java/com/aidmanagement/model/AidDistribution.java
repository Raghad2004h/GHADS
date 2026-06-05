package com.aidmanagement.model;

import java.time.LocalDate;

public class AidDistribution {

  private int distributionId;
  private int familyId;
  private int orgId;
  private int distributedBy;
  private LocalDate distributionDate;
  private String householdName;
  private String organizationName;
  private String coordinatorName;

  public AidDistribution() {}

  public int getDistributionId() {
    return distributionId;
  }

  public void setDistributionId(int distributionId) {
    this.distributionId = distributionId;
  }

  public int getFamilyId() {
    return familyId;
  }

  public void setFamilyId(int familyId) {
    this.familyId = familyId;
  }

  public int getOrgId() {
    return orgId;
  }

  public void setOrgId(int orgId) {
    this.orgId = orgId;
  }

  public int getDistributedBy() {
    return distributedBy;
  }

  public void setDistributedBy(int distributedBy) {
    this.distributedBy = distributedBy;
  }

  public LocalDate getDistributionDate() {
    return distributionDate;
  }

  public void setDistributionDate(LocalDate distributionDate) {
    this.distributionDate = distributionDate;
  }

  public String getHouseholdName() {
    return householdName;
  }

  public void setHouseholdName(String householdName) {
    this.householdName = householdName;
  }

  public String getOrganizationName() {
    return organizationName;
  }

  public void setOrganizationName(String organizationName) {
    this.organizationName = organizationName;
  }

  public String getCoordinatorName() {
    return coordinatorName;
  }

  public void setCoordinatorName(String coordinatorName) {
    this.coordinatorName = coordinatorName;
  }
}
