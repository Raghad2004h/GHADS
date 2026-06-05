package com.aidmanagement.dao;

import com.aidmanagement.config.DatabaseConnection;
import com.aidmanagement.model.Family;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FamilyDao {

  public List<Family> findAll() throws SQLException {
    String sql =
        "SELECT family_id, household_name, phone, location, family_size, national_id, "
            + "vulnerability_level, registration_date, last_aid_date FROM family ORDER BY household_name";
    return queryList(sql);
  }

  public Optional<Family> findById(int familyId) throws SQLException {
    String sql =
        "SELECT family_id, household_name, phone, location, family_size, national_id, "
            + "vulnerability_level, registration_date, last_aid_date FROM family WHERE family_id = ?";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, familyId);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapRow(rs));
        }
      }
    }
    return Optional.empty();
  }

  public Optional<Family> findByNationalId(String nationalId) throws SQLException {
    String sql =
        "SELECT family_id, household_name, phone, location, family_size, national_id, "
            + "vulnerability_level, registration_date, last_aid_date FROM family WHERE national_id = ?";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, nationalId);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapRow(rs));
        }
      }
    }
    return Optional.empty();
  }

  public boolean nationalIdExists(String nationalId, Integer excludeFamilyId) throws SQLException {
    String sql = "SELECT COUNT(*) FROM family WHERE national_id = ?";
    if (excludeFamilyId != null) {
      sql += " AND family_id <> ?";
    }
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, nationalId);
      if (excludeFamilyId != null) {
        ps.setInt(2, excludeFamilyId);
      }
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next() && rs.getInt(1) > 0;
      }
    }
  }

  public List<Family> searchForCoordinator(boolean highVulnerabilityFirst, boolean notYetServed)
      throws SQLException {
    StringBuilder sql = new StringBuilder(
        "SELECT f.family_id, f.household_name, f.phone, f.location, f.family_size, f.national_id, "
            + "f.vulnerability_level, f.registration_date, f.last_aid_date FROM family f ");
    if (notYetServed) {
      sql.append("WHERE f.family_id NOT IN (SELECT DISTINCT family_id FROM aid_distribution) ");
    }
    if (highVulnerabilityFirst) {
      sql.append("ORDER BY CASE f.vulnerability_level WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 ELSE 3 END, f.household_name");
    } else {
      sql.append("ORDER BY f.household_name");
    }
    return queryList(sql.toString());
  }

  public boolean insert(Family family) throws SQLException {
    String sql =
        "INSERT INTO family (household_name, phone, location, family_size, national_id, "
            + "vulnerability_level, registration_date, last_aid_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      bindFamily(ps, family);
      int affected = ps.executeUpdate();
      if (affected > 0) {
        try (ResultSet keys = ps.getGeneratedKeys()) {
          if (keys.next()) {
            family.setFamilyId(keys.getInt(1));
          }
        }
        return true;
      }
    }
    return false;
  }

  public boolean update(Family family) throws SQLException {
    String sql =
        "UPDATE family SET household_name = ?, phone = ?, location = ?, family_size = ?, national_id = ?, "
            + "vulnerability_level = ?, registration_date = ?, last_aid_date = ? WHERE family_id = ?";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      bindFamily(ps, family);
      ps.setInt(9, family.getFamilyId());
      return ps.executeUpdate() > 0;
    }
  }

  public void updateLastAidDate(int familyId, LocalDate date) throws SQLException {
    String sql = "UPDATE family SET last_aid_date = ? WHERE family_id = ?";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setDate(1, Date.valueOf(date));
      ps.setInt(2, familyId);
      ps.executeUpdate();
    }
  }

  public boolean delete(int familyId) throws SQLException {
    String sql = "DELETE FROM family WHERE family_id = ?";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, familyId);
      return ps.executeUpdate() > 0;
    }
  }

  public int countAll() throws SQLException {
    return count("SELECT COUNT(*) FROM family");
  }

  public int countServedGlobally() throws SQLException {
    return count(
        "SELECT COUNT(DISTINCT family_id) FROM aid_distribution");
  }

  public int countNotServedGlobally() throws SQLException {
    return count(
        "SELECT COUNT(*) FROM family WHERE family_id NOT IN (SELECT DISTINCT family_id FROM aid_distribution)");
  }

  public int countServedByOrganization(int orgId) throws SQLException {
    String sql = "SELECT COUNT(DISTINCT family_id) FROM aid_distribution WHERE org_id = ?";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, orgId);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next() ? rs.getInt(1) : 0;
      }
    }
  }

  private int count(String sql) throws SQLException {
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      return rs.next() ? rs.getInt(1) : 0;
    }
  }

  private List<Family> queryList(String sql) throws SQLException {
    List<Family> list = new ArrayList<>();
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        list.add(mapRow(rs));
      }
    }
    return list;
  }

  private void bindFamily(PreparedStatement ps, Family family) throws SQLException {
    ps.setString(1, family.getHouseholdName());
    ps.setString(2, family.getPhone());
    ps.setString(3, family.getLocation());
    ps.setInt(4, family.getFamilySize());
    ps.setString(5, family.getNationalId());
    ps.setString(6, family.getVulnerabilityLevel());
    ps.setDate(7, Date.valueOf(family.getRegistrationDate()));
    if (family.getLastAidDate() != null) {
      ps.setDate(8, Date.valueOf(family.getLastAidDate()));
    } else {
      ps.setNull(8, Types.DATE);
    }
  }

  private Family mapRow(ResultSet rs) throws SQLException {
    Family family = new Family();
    family.setFamilyId(rs.getInt("family_id"));
    family.setHouseholdName(rs.getString("household_name"));
    family.setPhone(rs.getString("phone"));
    family.setLocation(rs.getString("location"));
    family.setFamilySize(rs.getInt("family_size"));
    family.setNationalId(rs.getString("national_id"));
    family.setVulnerabilityLevel(rs.getString("vulnerability_level"));
    Date reg = rs.getDate("registration_date");
    if (reg != null) {
      family.setRegistrationDate(reg.toLocalDate());
    }
    Date last = rs.getDate("last_aid_date");
    if (last != null) {
      family.setLastAidDate(last.toLocalDate());
    }
    return family;
  }
}
