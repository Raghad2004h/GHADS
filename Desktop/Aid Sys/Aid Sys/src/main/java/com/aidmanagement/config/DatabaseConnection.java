package com.aidmanagement.config;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public final class DatabaseConnection {

  private static final DatabaseConnection INSTANCE = new DatabaseConnection();
  private static final String JDBC_URL = "jdbc:h2:./data/aid_db;AUTO_SERVER=TRUE;MODE=MySQL";
  private static final String USER = "sa";
  private static final String PASSWORD = "";

  private DatabaseConnection() {}

  public static DatabaseConnection getInstance() {
    return INSTANCE;
  }

  public Connection getConnection() throws SQLException {
    return DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
  }

  public void initializeDatabase() {
    try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
      runScript(stmt, "/sql/schema.sql");
      if (isEmpty(stmt, "SELECT COUNT(*) FROM users")) {
        runScript(stmt, "/sql/seed.sql");
      }
    } catch (SQLException e) {
      throw new IllegalStateException("Failed to initialize database", e);
    }
  }

  private boolean isEmpty(Statement stmt, String sql) throws SQLException {
    try (var rs = stmt.executeQuery(sql)) {
      return rs.next() && rs.getInt(1) == 0;
    }
  }

  private void runScript(Statement stmt, String resourcePath) throws SQLException {
    String script = readResource(resourcePath);
    for (String statement : script.split(";")) {
      String trimmed = statement.trim();
      if (!trimmed.isEmpty()) {
        stmt.execute(trimmed);
      }
    }
  }

  private String readResource(String path) {
    try (InputStream in = getClass().getResourceAsStream(path)) {
      if (in == null) {
        throw new IllegalStateException("Resource not found: " + path);
      }
      try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
        return reader.lines().collect(Collectors.joining("\n"));
      }
    } catch (Exception e) {
      throw new IllegalStateException("Failed to read resource: " + path, e);
    }
  }
}
