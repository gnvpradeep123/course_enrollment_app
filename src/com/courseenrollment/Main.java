package com.courseenrollment;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner SC = new Scanner(System.in);
    private static CourseService service;

    public static void main(String[] args) {

        try {
            FileManager fileManager = new FileManager();

            service = new CourseService(fileManager);

            System.out.println("Data loaded successfully.");

            runMainMenu();

        } catch (IOException ex) {

            System.out.println(
                    "Application could not start: " + ex.getMessage()
            );

        } finally {
            SC.close();
        }
    }

    // Main menu
    private static void runMainMenu() {

        int choice;

        do {
            System.out.println("\n===== COURSE ENROLLMENT MANAGEMENT SYSTEM =====");
            System.out.println("1. Register student");
            System.out.println("2. Admin menu");
            System.out.println("3. Student menu");
            System.out.println("0. Exit");

            choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    registerStudent();
                    break;

                case 2:
                    showAdminMenu();
                    break;

                case 3:
                    showStudentMenu();
                    break;

                case 0:
                    System.out.println("Thank you. Goodbye!");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 0);
    }

    // Admin menu
    private static void showAdminMenu() {

        Admin admin = new Admin();

        admin.showProfile();

        int choice;

        do {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. Add course");
            System.out.println("2. View courses");
            System.out.println("3. View students");
            System.out.println("4. View enrollments");
            System.out.println("5. View reports");
            System.out.println("0. Back");

            choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    addCourse();
                    break;

                case 2:
                    viewCourses();
                    break;

                case 3:
                    viewStudents();
                    break;

                case 4:
                    viewEnrollments();
                    break;

                case 5:
                    viewReports();
                    break;

                case 0:
                    System.out.println("Returning to main menu...");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 0);
    }

    // Student menu
    private static void showStudentMenu() {

        int studentId = readInt("Enter student ID: ");

        Student student = service.findStudent(studentId).orElse(null);

        if (student == null) {
            System.out.println("Student ID not found.");
            return;
        }

        student.showProfile();

        int choice;

        do {
            System.out.println("\n===== STUDENT MENU =====");
            System.out.println("1. View courses");
            System.out.println("2. Enroll in course");
            System.out.println("3. Cancel my enrollment");
            System.out.println("4. View my enrollment history");
            System.out.println("0. Back");

            choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    viewCourses();
                    break;

                case 2:
                    enrollStudent(studentId);
                    break;

                case 3:
                    cancelEnrollment(studentId);
                    break;

                case 4:
                    viewStudentHistory(studentId);
                    break;

                case 0:
                    System.out.println("Returning to main menu...");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 0);
    }

    // Register student
    private static void registerStudent() {

        try {
            String name = readText("Enter student name: ");
            String department = readText("Enter department: ");

            Student student = service.registerStudent(
                    name, department
            );

            System.out.println(
                    "Student registered successfully. ID: " +
                            student.getId()
            );

        } catch (IllegalArgumentException | IOException ex) {
            showError(ex);
        }
    }

    // Add course
    private static void addCourse() {

        try {
            String title = readText("Enter course title: ");
            String trainer = readText("Enter trainer name: ");

            String[] batches = Course.getBatches();

            System.out.println("Select batch:");

            for (int i = 0; i < batches.length; i++) {
                System.out.println((i + 1) + ". " + batches[i]);
            }

            int batchChoice = readInt("Enter batch choice: ");

            if (batchChoice < 1 || batchChoice > batches.length) {
                System.out.println("Invalid batch choice.");
                return;
            }

            int capacity = readInt("Enter capacity (1-1000): ");

            Course course = service.addCourse(
                    title,
                    trainer,
                    batches[batchChoice - 1],
                    capacity
            );

            System.out.println(
                    "Course added successfully. Course ID: " +
                            course.getId()
            );

        } catch (IllegalArgumentException | IOException ex) {
            showError(ex);
        }
    }

    // View courses
    private static void viewCourses() {

        List<Course> courses = service.getCourses();

        if (courses.isEmpty()) {
            System.out.println("No records found.");
            return;
        }

        System.out.println(
                "\nID | Course | Trainer | Batch | Capacity | Enrolled | Free seats"
        );

        for (Course c : courses) {
            c.showDetails(service.countActive(c.getId()));
        }
    }

    // View students
    private static void viewStudents() {

        if (service.getStudents().isEmpty()) {
            System.out.println("No records found.");
            return;
        }

        for (Student student : service.getStudents()) {
            student.showProfile();
        }
    }

    // View enrollments
    private static void viewEnrollments() {

        if (service.getEnrollments().isEmpty()) {
            System.out.println("No records found.");
            return;
        }

        for (Enrollment e : service.getEnrollments()) {

            System.out.println(
                    "Enrollment ID: " + e.getId() +
                            " | Student ID: " + e.getStudentId() +
                            " | Course ID: " + e.getCourseId() +
                            " | Status: " + e.getStatus()
            );
        }
    }

    // Enroll student
    private static void enrollStudent(int studentId) {

        try {
            viewCourses();

            int courseId = readInt("Enter course ID to enroll: ");

            Enrollment e = service.enroll(studentId, courseId);

            System.out.println(
                    "Enrollment " + e.getId() +
                            " saved. Status: " + e.getStatus()
            );

            Course course = service.findCourse(courseId).orElseThrow();

            System.out.println(
                    "Free seats: " +
                            (course.getCapacity() - service.countActive(courseId))
            );

        } catch (IllegalArgumentException | IOException ex) {
            showError(ex);
        }
    }

    // Cancel enrollment
    private static void cancelEnrollment(int studentId) {

        try {
            int enrollmentId = readInt(
                    "Enter enrollment ID to cancel: "
            );

            Enrollment e = service.cancelEnrollment(
                    studentId, enrollmentId
            );

            System.out.println(
                    "Enrollment " + e.getId() +
                            " saved. Status: " + e.getStatus()
            );

        } catch (IllegalArgumentException | IOException ex) {
            showError(ex);
        }
    }

    // View student history
    private static void viewStudentHistory(int studentId) {

        List<Enrollment> history =
                service.getStudentHistory(studentId);

        if (history.isEmpty()) {
            System.out.println("No enrollment history found.");
            return;
        }

        for (Enrollment e : history) {

            Course course = service.findCourse(e.getCourseId())
                    .orElse(null);

            String courseName = course == null
                    ? "Unknown course"
                    : course.getTitle();

            System.out.println(
                    "Enrollment ID: " + e.getId() +
                            " | Course: " + courseName +
                            " | Status: " + e.getStatus()
            );
        }
    }

    // Reports
    private static void viewReports() {

        List<String> report = service.buildReport();

        for (String line : report) {
            System.out.println(line);
        }

        String answer = readText(
                "Save report to data/report.txt? (y/n): "
        );

        if (answer.equalsIgnoreCase("y")) {

            try {
                service.saveReport();
                System.out.println("Report saved successfully.");

            } catch (IOException ex) {
                showError(ex);
            }
        }
    }

    // Integer input validation
    private static int readInt(String prompt) {

        while (true) {

            System.out.print(prompt);

            String value = SC.nextLine().trim();

            try {
                return Integer.parseInt(value);

            } catch (NumberFormatException ex) {
                System.out.println(
                        "Please enter a valid whole number."
                );
            }
        }
    }

    // String input
    private static String readText(String prompt) {

        System.out.print(prompt);

        return SC.nextLine().trim();
    }

    // Display errors
    private static void showError(Exception ex) {

        System.out.println(
                "Operation failed: " + ex.getMessage()
        );
    }
}
