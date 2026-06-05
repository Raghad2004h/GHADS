package com.aidmanagement.dao;

import com.aidmanagement.config.DatabaseConnection;
import com.aidmanagement.model.AidDistribution;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AidDistributionDao {

  public List<AidDistribution> findAllWithDetails() throws SQLException {
    String sql =
        "SELECT d.distribution_id, d.family_id, d.org_id, d.distributed_by, d.distribution_date, "
            + "f.household_name, o.name AS org_name, u.full_name AS coordinator_name "
            + "FROM aid_distribution d "
            + "JOIN family f ON d.family_id = f.family_id "
            + "JOIN organization o ON d.org_id = o.org_id "
            + "JOIN users u ON d.distributed_by = u.user_id "
            + "ORDER BY d.distribution_date DESC";
    return queryWithDetails(sql);
  }

  public List<AidDistribution> findByOrganization(int orgId) throws SQLException {
    String sql =
        "SELECT d.distribution_id, d.family_id, d.org_id, d.distributed_by, d.distribution_date, "
            + "f.household_name, o.name AS org_name, u.full_name AS coordinator_name "
            + "FROM aid_distribution d "
            + "JOIN family f ON d.family_id = f.family_id "
            + "JOIN organization o ON d.org_id = o.org_id "
            + "JOIN users u ON d.distributed_by = u.user_id "
            + "WHERE d.org_id = ? ORDER BY d.distribution_date DESC";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, orgId);
      return queryWithDetails(ps);
    }
  }

  public Optional<AidDistribution> findMostRecentForFamily(int familyId) throws SQLException {
    String sql =
        "SELECT d.distribution_id, d.family_id, d.org_id, d.distributed_by, d.distribution_date, "
            + "f.household_name, o.name AS org_name, u.full_name AS coordinator_name "
            + "FROM aid_distribution d "
            + "JOIN family f ON d.family_id = f.family_id "
            + "JOIN organization o ON d.org_id = o.org_id "
            + "JOIN users u ON d.distributed_by = u.user_id "
            + "WHERE d.family_id = ? ORDER BY d.distribution_date DESC LIMIT 1";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, familyId);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapDetailRow(rs));
        }
      }
    }
    return Optional.empty();
  }

  public boolean insert(AidDistribution distribution) throws SQLException {
    String sql =
        "INSERT INTO aid_distribution (family_id, org_id, distributed_by, distribution_date) "
            + "VALUES (?, ?, ?, ?)";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      ps.setInt(1, distribution.getFamilyId());
      ps.setInt(2, distribution.getOrgId());
      ps.setInt(3, distribution.getDistributedBy());
      ps.setDate(4, Date.valueOf(distribution.getDistributionDate()));
      int affected = ps.executeUpdate();
      if (affected > 0) {
        try (ResultSet keys = ps.getGeneratedKeys()) {
          if (keys.next()) {
            distribution.setDistributionId(keys.getInt(1));
          }
        }
        return true;
      }
    }
    return false;
  }

  private List<AidDistribution> queryWithDetails(String sql) throws SQLException {
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      return queryWithDetails(ps);
    }
  }

  private List<AidDistribution> queryWithDetails(PreparedStatement ps) throws SQLException {
    List<AidDistribution> list = new ArrayList<>();
    try (ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        list.add(mapDetailRow(rs));
      }
    }
    return list;
  }

  private AidDistribution mapDetailRow(ResultSet rs) throws SQLException {
    AidDistribution d = new AidDistribution();
    d.setDistributionId(rs.getInt("distribution_id"));
    d.setFamilyId(rs.getInt("family_id"));
    d.setOrgId(rs.getInt("org_id"));
    d.setDistributedBy(rs.getInt("distributed_by"));
    Date distDate = rs.getDate("distribution_date");
    if (distDate != null) {
      d.setDistributionDate(distDate.toLocalDate());
    }
    d.setHouseholdName(rs.getString("household_name"));
    d.setOrganizationName(rs.getString("org_name"));
    d.setCoordinatorName(rs.getString("coordinator_name"));
    return d;
  }

  public boolean isWithinLast30Days(LocalDate distributionDate, LocalDate referenceDate) {
    if (distributionDate == null) {
      return false;
    }
    return !distributionDate.isBefore(referenceDate.minusDays(30));
  }
}
