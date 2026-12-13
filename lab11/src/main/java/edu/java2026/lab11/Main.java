package edu.java2026.lab11;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Scanner;

public final class Main {
    private static final String EMPLOYEE_PROMPT = "Номер співробітника:";
    private static final String EMPLOYEE_NOT_FOUND = "Співробітника не знайдено.";

    public static void main(String[] args) {
        try (Connection connection = Database.open();
             Scanner input = new Scanner(System.in, StandardCharsets.UTF_8)) {
            Database.initialize(connection);
            run(input, new EmployeeRepository(connection));
        } catch (IOException | SQLException e) {
            System.err.println("Could not open the database. " + e.getMessage());
        }
    }

    private static void run(Scanner input, EmployeeRepository repository) {
        while (true) {
            System.out.print("""

                    1. Усі співробітники
                    2. Усі завдання
                    3. Співробітники відділу
                    4. Додати завдання співробітнику
                    5. Завдання співробітника
                    6. Видалити співробітника разом із його завданнями
                    0. Вихід
                    >\s""");
            if (!input.hasNextLine()) {
                return;
            }
            try {
                switch (input.nextLine().strip()) {
                    case "1" -> showEmployees(repository.employees());
                    case "2" -> showTasks(repository.tasks());
                    case "3" -> showEmployees(repository.employeesInDepartment(readId(input, "Номер відділу:")));
                    case "4" -> addTask(input, repository);
                    case "5" -> showTasks(repository.tasksForEmployee(readId(input, EMPLOYEE_PROMPT)));
                    case "6" -> {
                        boolean deleted = repository.deleteEmployee(readId(input, EMPLOYEE_PROMPT));
                        System.out.println(deleted ? "Співробітника видалено." : EMPLOYEE_NOT_FOUND);
                    }
                    case "0" -> { return; }
                    default -> System.out.println("Оберіть пункт меню.");
                }
            } catch (NoSuchElementException e) {
                return;
            } catch (IllegalArgumentException e) {
                System.err.println(e.getMessage());
            } catch (SQLException e) {
                System.err.println("Database query failed. " + e.getMessage());
            }
        }
    }

    private static void addTask(Scanner input, EmployeeRepository repository) throws SQLException {
        int employeeId = readId(input, EMPLOYEE_PROMPT);
        System.out.println("Опис завдання (до 50 символів):");
        String description = input.nextLine().strip();
        if (description.isEmpty() || description.codePointCount(0, description.length()) > 50
                || description.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("Enter a task description between 1 and 50 characters.");
        }
        boolean added = repository.addTask(employeeId, description);
        System.out.println(added ? "Завдання додано." : EMPLOYEE_NOT_FOUND);
    }

    private static int readId(Scanner input, String prompt) {
        System.out.println(prompt);
        String value = input.nextLine().strip();
        try {
            int id = Integer.parseInt(value);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ignored) {
        }
        throw new IllegalArgumentException("The ID must be a positive integer.");
    }

    private static void showEmployees(List<EmployeeRepository.Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("Співробітників не знайдено.");
        }
        for (EmployeeRepository.Employee employee : employees) {
            System.out.printf("%d | %s %s | %s | відділ %d (%s)%n", employee.id(), employee.lastName(),
                    employee.firstName(), Objects.toString(employee.position(), "—"),
                    employee.departmentId(), employee.departmentName());
        }
    }

    private static void showTasks(List<EmployeeRepository.Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("Завдань не знайдено.");
        }
        for (EmployeeRepository.Task task : tasks) {
            System.out.printf("%d | %s | співробітник %d%n", task.id(), task.description(), task.employeeId());
        }
    }
}
