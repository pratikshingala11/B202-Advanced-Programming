package ui;

import exception.StudentNotFoundException;
import model.Person;
import model.Student;
import service.StudentService;

import java.util.List;
import java.util.Map;

public class ConsoleMenu {

    private static final String THICK_LINE =
            "============================================================";
    private static final String THIN_LINE  =
            "------------------------------------------------------------";

    private final StudentService service;
    private final InputHandler   input;

    public ConsoleMenu(StudentService service, InputHandler input) {
        this.service = service;
        this.input   = input;
    }

    public void start() {
        printBanner();
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = input.readInt("  Enter your choice: ");
            System.out.println();

            switch (choice) {
                case 1 -> handleAddStudent();
                case 2 -> handleViewAllStudents();
                case 3 -> handleSearchStudent();
                case 4 -> handleUpdateStudent();
                case 5 -> handleDeleteStudent();
                case 6 -> handleViewStatistics();
                case 7 -> {
                    running = false;
                    handleExit();
                }
                default -> {
                    if (choice == Integer.MIN_VALUE) {
                        printError("Invalid input. Please enter a number between 1 and 7.");
                    } else {
                        printError("Option '" + choice + "' is not valid. Choose 1-7.");
                    }
                    input.pressEnterToContinue();
                }
            }
        }
    }

    private void printBanner() {
        System.out.println();
        System.out.println(THICK_LINE);
        System.out.println("        STUDENT MANAGEMENT SYSTEM");
        System.out.println("        Advanced Programming - B202");
        System.out.println(THICK_LINE);
        System.out.println();
    }

    private void printMainMenu() {
        System.out.println(THICK_LINE);
        System.out.println("  MAIN MENU");
        System.out.println(THIN_LINE);
        System.out.println("  1. Add New Student");
        System.out.println("  2. View All Students");
        System.out.println("  3. Search Student by ID");
        System.out.println("  4. Update Student Details");
        System.out.println("  5. Delete Student");
        System.out.println("  6. View Student Statistics");
        System.out.println("  7. Exit Application");
        System.out.println(THICK_LINE);
    }

    private void handleAddStudent() {
        printHeader("ADD NEW STUDENT");

        String studentId = input.readLine("  Student ID        (e.g. STU1001) : ");
        String firstName = input.readLine("  First Name                       : ");
        String lastName  = input.readLine("  Last Name                        : ");
        String ageRaw    = input.readLine("  Age                              : ");
        String email     = input.readLine("  Email Address                    : ");
        String course    = input.readLine("  Course Name                      : ");
        String contact   = input.readLine("  Contact Number                   : ");
        String enrolDate = input.readLine("  Enrollment Date (YYYY-MM-DD)     : ");

        try {
            service.addStudent(studentId, firstName, lastName, ageRaw,
                               email, course, contact, enrolDate);
            printSuccess("Student '" + studentId.trim().toUpperCase() +
                         "' has been registered successfully.");
        } catch (IllegalArgumentException e) {
            printError(e.getMessage());
        } catch (Exception e) {
            printError("An unexpected error occurred: " + e.getMessage());
        }

        input.pressEnterToContinue();
    }

    private void handleViewAllStudents() {
        printHeader("ALL REGISTERED STUDENTS");

        List<Student> students = service.getAllStudents();

        if (students.isEmpty()) {
            System.out.println("  No students are currently registered.");
            input.pressEnterToContinue();
            return;
        }

        System.out.printf("  %-10s %-20s %-5s %-28s %-20s%n",
                "ID", "FULL NAME", "AGE", "EMAIL", "COURSE");
        System.out.println(THIN_LINE + THIN_LINE.substring(0, 30));

        for (Student s : students) {
            System.out.printf("  %-10s %-20s %-5d %-28s %-20s%n",
                    s.getStudentId(),
                    truncate(s.getFullName(), 20),
                    s.getAge(),
                    truncate(s.getEmail(), 28),
                    truncate(s.getCourse(), 20));
        }

        System.out.println(THIN_LINE);
        System.out.printf("  Total Students: %d%n", students.size());
        System.out.println(THICK_LINE);

        input.pressEnterToContinue();
    }

    private void handleSearchStudent() {
        printHeader("SEARCH STUDENT BY ID");

        String id = input.readLine("  Enter Student ID: ");

        if (id.isBlank()) {
            printError("Student ID cannot be empty.");
            input.pressEnterToContinue();
            return;
        }

        try {
            Student student = service.searchById(id);
            System.out.println("\n  Student found:");
            displayStudentViaPersonRef(student);
        } catch (StudentNotFoundException e) {
            printError("No student found with ID: " + id.toUpperCase());
        } catch (IllegalArgumentException e) {
            printError(e.getMessage());
        }

        input.pressEnterToContinue();
    }

    private void handleUpdateStudent() {
        printHeader("UPDATE STUDENT DETAILS");

        String id = input.readLine("  Enter Student ID to update: ");

        if (id.isBlank()) {
            printError("Student ID cannot be empty.");
            input.pressEnterToContinue();
            return;
        }

        Student existing;
        try {
            existing = service.searchById(id);
        } catch (StudentNotFoundException e) {
            printError("No student found with ID: " + id.toUpperCase());
            input.pressEnterToContinue();
            return;
        }

        System.out.println("\n  Current details:");
        existing.displayDetails();

        boolean confirm = input.readConfirmation(
                "  Do you want to update this student's details? (Y/N): ");
        if (!confirm) {
            System.out.println("  Update cancelled.");
            input.pressEnterToContinue();
            return;
        }

        System.out.println("\n  Enter new values below (press [Enter] to keep the current value):\n");

        String firstName = input.readLine(String.format("  First Name   [%s]: ", existing.getFirstName()));
        String lastName  = input.readLine(String.format("  Last Name    [%s]: ", existing.getLastName()));
        String ageRaw    = input.readLine(String.format("  Age          [%d]: ", existing.getAge()));
        String email     = input.readLine(String.format("  Email        [%s]: ", existing.getEmail()));
        String course    = input.readLine(String.format("  Course       [%s]: ", existing.getCourse()));
        String contact   = input.readLine(String.format("  Contact      [%s]: ", existing.getContactNumber()));
        String enrolDate = input.readLine(String.format("  Enroll Date  [%s]: ", existing.getEnrollmentDate()));

        try {
            service.updateStudent(id, firstName, lastName, ageRaw,
                                  email, course, contact, enrolDate);
            printSuccess("Student '" + existing.getStudentId() + "' updated successfully.");
        } catch (IllegalArgumentException | StudentNotFoundException e) {
            printError(e.getMessage());
        } catch (Exception e) {
            printError("An unexpected error occurred: " + e.getMessage());
        }

        input.pressEnterToContinue();
    }

    private void handleDeleteStudent() {
        printHeader("DELETE STUDENT");

        String id = input.readLine("  Enter Student ID to delete: ");

        if (id.isBlank()) {
            printError("Student ID cannot be empty.");
            input.pressEnterToContinue();
            return;
        }

        Student student;
        try {
            student = service.searchById(id);
        } catch (StudentNotFoundException e) {
            printError("No student found with ID: " + id.toUpperCase());
            input.pressEnterToContinue();
            return;
        }

        System.out.println("\n  Student to be deleted:");
        student.displayDetails();

        boolean confirm = input.readConfirmation(
                "  Are you sure you want to delete this student? (Y/N): ");

        if (!confirm) {
            System.out.println("\n  Deletion cancelled. Record has been retained.");
        } else {
            try {
                service.deleteStudent(id);
                printSuccess("Student '" + student.getStudentId() +
                             "' has been permanently removed.");
            } catch (StudentNotFoundException e) {
                printError(e.getMessage());
            } catch (Exception e) {
                printError("An unexpected error occurred: " + e.getMessage());
            }
        }

        input.pressEnterToContinue();
    }

    @SuppressWarnings("unchecked")
    private void handleViewStatistics() {
        printHeader("STUDENT STATISTICS");

        Map<String, Object> stats = service.getStatistics();
        int total = (int) stats.get("totalStudents");

        if (total == 0) {
            System.out.println("  No students are currently registered. Statistics unavailable.");
            input.pressEnterToContinue();
            return;
        }

        System.out.printf("  %-30s : %d%n",  "Total Registered Students", total);
        System.out.printf("  %-30s : %.2f%n", "Average Age",
                (double) stats.get("averageAge"));
        System.out.printf("  %-30s : %d%n",  "Youngest Student Age",
                (int) stats.get("youngestAge"));
        System.out.printf("  %-30s : %d%n",  "Oldest Student Age",
                (int) stats.get("oldestAge"));

        System.out.println("\n  Students per Course:");
        System.out.println(THIN_LINE);

        Map<String, Integer> courseBreakdown =
                (Map<String, Integer>) stats.get("courseBreakdown");
        courseBreakdown.forEach((course, count) ->
                System.out.printf("  %-38s : %d student(s)%n", course, count));

        System.out.println(THICK_LINE);

        input.pressEnterToContinue();
    }

    private void handleExit() {
        System.out.println(THICK_LINE);
        System.out.println("  Thank you for using the Student Management System.");
        System.out.println("  Goodbye!");
        System.out.println(THICK_LINE);
    }

    private void displayStudentViaPersonRef(Student student) {
        Person person = student;
        person.displayDetails();
    }

    private void printHeader(String title) {
        System.out.println(THICK_LINE);
        System.out.println("  " + title);
        System.out.println(THIN_LINE);
    }

    private void printSuccess(String message) {
        System.out.println("\n  [SUCCESS] " + message);
    }

    private void printError(String message) {
        System.out.println("\n  [ERROR]   " + message);
    }

    private static String truncate(String s, int maxLen) {
        if (s == null) return "";
        return s.length() <= maxLen ? s : s.substring(0, maxLen - 1) + "...";
    }
}
