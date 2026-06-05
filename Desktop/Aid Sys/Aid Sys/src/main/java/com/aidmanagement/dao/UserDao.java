package com.aidmanagement.dao;

import com.aidmanagement.config.DatabaseConnection;
import com.aidmanagement.model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao {

  public Optional<User> authenticate(String username, String password) throws SQLException {
    String sql =
        "SELECT u.user_id, u.username, u.password, u.full_name, u.email, u.role, u.org_id, o.name AS org_name "
            + "FROM users u LEFT JOIN organization o ON u.org_id = o.org_id "
            + "WHERE u.username = ? AND u.password = ?";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, username);
      ps.setString(2, password);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapRow(rs));
        }
      }
    }
    return Optional.empty();
  }

  public List<User> findAllCoordinators() throws SQLException {
    String sql =
        "SELECT u.user_id, u.username, u.password, u.full_name, u.email, u.role, u.org_id, o.name AS org_name "
            + "FROM users u LEFT JOIN organization o ON u.org_id = o.org_id "
            + "WHERE u.role = 'COORDINATOR' ORDER BY u.username";
    List<User> list = new ArrayList<>();
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        list.add(mapRow(rs));
      }
    }
    return list;
  }

  public Optional<User> findById(int userId) throws SQLException {
    String sql =
        "SELECT u.user_id, u.username, u.password, u.full_name, u.email, u.role, u.org_id, o.name AS org_name "
            + "FROM users u LEFT JOIN organization o ON u.org_id = o.org_id WHERE u.user_id = ?";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, userId);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapRow(rs));
        }
      }
    }
    return Optional.empty();
  }

  public boolean usernameExists(String username, Integer excludeUserId) throws SQLException {
    return exists("username", username, excludeUserId);
  }

  public boolean emailExists(String email, Integer excludeUserId) throws SQLException {
    return exists("email", email, excludeUserId);
  }

  private boolean exists(String column, String value, Integer excludeUserId) throws SQLException {
    String sql = "SELECT COUNT(*) FROM users WHERE " + column + " = ?";
    if (excludeUserId != null) {
      sql += " AND user_id <> ?";
    }
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, value);
      if (excludeUserId != null) {
        ps.setInt(2, excludeUserId);
      }
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next() && rs.getInt(1) > 0;
      }
    }
  }

  public boolean insert(User user) throws SQLException {
    String sql =
        "INSERT INTO users (username, password, full_name, email, role, org_id) VALUES (?, ?, ?, ?, ?, ?)";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, user.getUsername());
      ps.setString(2, user.getPassword());
      ps.setString(3, user.getFullName());
      ps.setString(4, user.getEmail());
      ps.setString(5, user.getRole());
      if (user.getOrgId() != null) {
        ps.setInt(6, user.getOrgId());
      } else {
        ps.setNull(6, Types.INTEGER);
      }
      int affected = ps.executeUpdate();
      if (affected > 0) {
        try (ResultSet keys = ps.getGeneratedKeys()) {
          if (keys.next()) {
            user.setUserId(keys.getInt(1));
          }
        }
        return true;
      }
    }
    return false;
  }

  public boolean update(User user) throws SQLException {
    String sql =
        "UPDATE users SET username = ?, password = ?, full_name = ?, email = ?, role = ?, org_id = ? WHERE user_id = ?";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, user.getUsername());
      ps.setString(2, user.getPassword());
      ps.setString(3, user.getFullName());
      ps.setString(4, user.getEmail());
      ps.setString(5, user.getRole());
      if (user.getOrgId() != null) {
        ps.setInt(6, user.getOrgId());
      } else {
        ps.setNull(6, Types.INTEGER);
      }
      ps.setInt(7, user.getUserId());
      return ps.executeUpdate() > 0;
    }
  }

  public boolean updatePassword(int userId, String newPassword) throws SQLException {
    String sql = "UPDATE users SET password = ? WHERE user_id = ?";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, newPassword);
      ps.setInt(2, userId);
      return ps.executeUpdate() > 0;
    }
  }

  public boolean delete(int userId) throws SQLException {
    String sql = "DELETE FROM users WHERE user_id = ?";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, userId);
      return ps.executeUpdate() > 0;
    }
  }

  public int countCoordinators() throws SQLException {
    String sql = "SELECT COUNT(*) FROM users WHERE role = 'COORDINATOR'";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      return rs.next() ? rs.getInt(1) : 0;
    }
  }

  private User mapRow(ResultSet rs) throws SQLException {
    User user = new User();
    user.setUserId(rs.getInt("user_id"));
    user.setUsername(rs.getString("username"));
    user.setPassword(rs.getString("password"));
    user.setFullName(rs.getString("full_name"));
    user.setEmail(rs.getString("email"));
    user.setRole(rs.getString("role"));
    int orgId = rs.getInt("org_id");
    if (!rs.wasNull()) {
      user.setOrgId(orgId);
    }
    user.setOrganizationName(rs.getString("org_name"));
    return user;
  }
}
