package edu.java2026.lab11;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

final class EmployeeRepository {
    record Employee(int id, String lastName, String firstName, String position,
                    int departmentId, String departmentName) {}

    record Task(int id, String description, int employeeId) {}

    private static final String EMPLOYEES = """
            SELECT e.id, e.last_name, e.first_name, e.position, d.id AS department_id, d.name
            FROM employees e JOIN departments d ON d.id = e.department_id
            """;
    private static final String TASKS = "SELECT id, description, employee_id FROM tasks";

    private final Connection connection;

    EmployeeRepository(Connection connection) {
        this.connection = connection;
    }

    List<Employee> employees() throws SQLException {
        return queryEmployees(EMPLOYEES + " ORDER BY e.id", null);
    }

    List<Employee> employeesInDepartment(int departmentId) throws SQLException {
        return queryEmployees(EMPLOYEES + " WHERE d.id = ? ORDER BY e.id", departmentId);
    }

    List<Task> tasks() throws SQLException {
        return queryTasks(TASKS + " ORDER BY id", null);
    }

    List<Task> tasksForEmployee(int employeeId) throws SQLException {
        return queryTasks(TASKS + " WHERE employee_id = ? ORDER BY id", employeeId);
    }

    boolean addTask(int employeeId, String description) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO tasks (description, employee_id)
                SELECT ?, id FROM employees WHERE id = ?
                """)) {
            statement.setString(1, description);
            statement.setInt(2, employeeId);
            return statement.executeUpdate() == 1;
        }
    }

    boolean deleteEmployee(int employeeId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM employees WHERE id = ?")) {
            statement.setInt(1, employeeId);
            return statement.executeUpdate() == 1;
        }
    }

    private List<Employee> queryEmployees(String sql, Integer departmentId) throws SQLException {
        List<Employee> result = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            if (departmentId != null) {
                statement.setInt(1, departmentId);
            }
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    result.add(new Employee(rows.getInt("id"), rows.getString("last_name"),
                            rows.getString("first_name"), rows.getString("position"),
                            rows.getInt("department_id"), rows.getString("name")));
                }
            }
        }
        return result;
    }

    private List<Task> queryTasks(String sql, Integer employeeId) throws SQLException {
        List<Task> result = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            if (employeeId != null) {
                statement.setInt(1, employeeId);
            }
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    result.add(new Task(rows.getInt("id"), rows.getString("description"), rows.getInt("employee_id")));
                }
            }
        }
        return result;
    }
}
