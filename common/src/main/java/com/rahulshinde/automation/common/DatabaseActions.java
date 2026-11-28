package com.rahulshinde.automation.common;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC helpers that use prepared statements and environment-only credentials.
 */
public final class DatabaseActions {
	private DatabaseActions() {
	}

	public static List<Map<String, Object>> query(String sql, Object... parameters) throws SQLException {
		try (Connection connection = connection(); PreparedStatement statement = connection.prepareStatement(sql)) {
			bind(statement, parameters);
			try (ResultSet results = statement.executeQuery()) {
				ResultSetMetaData metadata = results.getMetaData();
				int columns = metadata.getColumnCount();
				List<Map<String, Object>> rows = new ArrayList<>();
				while (results.next()) {
					Map<String, Object> row = new LinkedHashMap<>();
					for (int column = 1; column <= columns; column++) {
						row.put(metadata.getColumnLabel(column), results.getObject(column));
					}
					rows.add(row);
				}
				return rows;
			}
		}
	}

	public static Object singleValue(String sql, Object... parameters) throws SQLException {
		List<Map<String, Object>> rows = query(sql, parameters);
		return rows.isEmpty() ? null : rows.get(0).values().iterator().next();
	}

	public static int executeUpdate(String sql, Object... parameters) throws SQLException {
		try (Connection connection = connection(); PreparedStatement statement = connection.prepareStatement(sql)) {
			bind(statement, parameters);
			return statement.executeUpdate();
		}
	}

	private static Connection connection() throws SQLException {
		return java.sql.DriverManager.getConnection(requiredEnvironment("DB_URL"), requiredEnvironment("DB_USERNAME"),
				requiredEnvironment("DB_PASSWORD"));
	}

	private static void bind(PreparedStatement statement, Object... parameters) throws SQLException {
		for (int index = 0; index < parameters.length; index++)
			statement.setObject(index + 1, parameters[index]);
	}

	private static String requiredEnvironment(String name) {
		String value = System.getenv(name);
		if (value == null || value.isBlank())
			throw new IllegalStateException("Set " + name + " to use database helpers.");
		return value;
	}
}
