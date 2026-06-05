package com.aidmanagement.dao;

import com.aidmanagement.config.DatabaseConnection;
import com.aidmanagement.model.Organization;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrganizationDao {

  public List<Organization> findAll() throws SQLException {
    String sql = "SELECT org_id, name, type, contact_info FROM organization ORDER BY name";
    List<Organization> list = new ArrayList<>();
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        list.add(mapRow(rs));
      }
    }
    return list;
  }

  public Optional<Organization> findById(int orgId) throws SQLException {
    String sql = "SELECT org_id, name, type, contact_info FROM organization WHERE org_id = ?";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, orgId);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapRow(rs));
        }
      }
    }
    return Optional.empty();
  }

  public boolean insert(Organization org) throws SQLException {
    String sql = "INSERT INTO organization (name, type, contact_info) VALUES (?, ?, ?)";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, org.getName());
      ps.setString(2, org.getType());
      ps.setString(3, org.getContactInfo());
      int affected = ps.executeUpdate();
      if (affected > 0) {
        try (ResultSet keys = ps.getGeneratedKeys()) {
          if (keys.next()) {
            org.setOrgId(keys.getInt(1));
          }
        }
        return true;
      }
    }
    return false;
  }

  public boolean update(Organization org) throws SQLException {
    String sql = "UPDATE organization SET name = ?, type = ?, contact_info = ? WHERE org_id = ?";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, org.getName());
      ps.setString(2, org.getType());
      ps.setString(3, org.getContactInfo());
      ps.setInt(4, org.getOrgId());
      return ps.executeUpdate() > 0;
    }
  }

  public boolean delete(int orgId) throws SQLException {
    String sql = "DELETE FROM organization WHERE org_id = ?";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, orgId);
      return ps.executeUpdate() > 0;
    }
  }

  public int countAll() throws SQLException {
    return count("SELECT COUNT(*) FROM organization");
  }

  private int count(String sql) throws SQLException {
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      return rs.next() ? rs.getInt(1) : 0;
    }
  }

  private Organization mapRow(ResultSet rs) throws SQLException {
    return new Organization(
        rs.getInt("org_id"),
        rs.getString("name"),
        rs.getString("type"),
        rs.getString("contact_info"));
  }
}
