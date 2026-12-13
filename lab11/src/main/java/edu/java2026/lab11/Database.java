package edu.java2026.lab11;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

final class Database {
    private Database() {}

    static Connection open() throws IOException, SQLException {
        Properties settings = new Properties();
        try (InputStream input = Database.class.getResourceAsStream("/database.properties")) {
            if (input == null) {
                throw new IOException("The database.properties file is missing.");
            }
            settings.load(input);
        }
        String url = (String) settings.remove("url");
        return DriverManager.getConnection(System.getProperty("lab11.db.url", url), settings);
    }

    static void initialize(Connection connection) throws SQLException {
        connection.setAutoCommit(false);
        try (Statement statement = connection.createStatement()) {
            if (schemaVersion(statement) == 0) {
                createSchema(statement);
                insertSampleData(statement);
                statement.execute("PRAGMA user_version = 1");
            }
        } catch (SQLException failure) {
            try {
                connection.rollback();
            } catch (SQLException rollbackFailure) {
                failure.addSuppressed(rollbackFailure);
            }
            throw failure;
        }
        connection.setAutoCommit(true);
    }

    private static int schemaVersion(Statement statement) throws SQLException {
        try (ResultSet result = statement.executeQuery("PRAGMA user_version")) {
            result.next();
            return result.getInt(1);
        }
    }

    private static void createSchema(Statement statement) throws SQLException {
        statement.executeUpdate("""
                CREATE TABLE departments (
                    id INTEGER PRIMARY KEY,
                    name CHAR(30) NOT NULL CHECK (length(name) BETWEEN 1 AND 30),
                    phone CHAR(15) CHECK (length(phone) <= 15)
                )
                """);
        statement.executeUpdate("""
                CREATE TABLE employees (
                    id INTEGER PRIMARY KEY,
                    last_name VARCHAR(20) NOT NULL CHECK (length(last_name) BETWEEN 1 AND 20),
                    first_name VARCHAR(10) NOT NULL CHECK (length(first_name) BETWEEN 1 AND 10),
                    position VARCHAR(20) CHECK (length(position) <= 20),
                    department_id INTEGER NOT NULL REFERENCES departments(id)
                )
                """);
        statement.executeUpdate("""
                CREATE TABLE tasks (
                    id INTEGER PRIMARY KEY,
                    description VARCHAR(50) NOT NULL CHECK (length(trim(description)) > 0 AND length(description) <= 50),
                    employee_id INTEGER NOT NULL REFERENCES employees(id) ON DELETE CASCADE
                )
                """);
        statement.executeUpdate("CREATE INDEX employees_by_department ON employees(department_id)");
        statement.executeUpdate("CREATE INDEX tasks_by_employee ON tasks(employee_id)");
    }

    private static void insertSampleData(Statement statement) throws SQLException {
        statement.executeUpdate("""
                INSERT INTO departments (id, name, phone) VALUES
                (1, 'Розробка', '+380441112233'),
                (2, 'Підтримка', '+380445556677'),
                (3, 'Кадри', NULL)
                """);
        statement.executeUpdate("""
                INSERT INTO employees (id, last_name, first_name, position, department_id) VALUES
                (1, 'Коваль', 'Олена', 'Розробниця', 1),
                (2, 'Бондар', 'Андрій', 'Тестувальник', 1),
                (3, 'Мельник', 'Ірина', 'Інженерка', 2),
                (4, 'Ткаченко', 'Олег', NULL, 3)
                """);
        statement.executeUpdate("""
                INSERT INTO tasks (id, description, employee_id) VALUES
                (1, 'Підготувати схему бази даних', 1),
                (2, 'Перевірити роботу меню', 2),
                (3, 'Оновити інструкцію користувача', 3),
                (4, 'Підготувати звіт за місяць', 1)
                """);
    }
}
