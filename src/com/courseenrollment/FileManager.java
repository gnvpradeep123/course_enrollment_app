package com.courseenrollment;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class FileManager {

    private final Path dataDirectory;
    private final Path studentsFile;
    private final Path coursesFile;
    private final Path enrollmentsFile;
    private final Path reportFile;

    public FileManager() throws IOException {
        this(Path.of("data"));
    }

    public FileManager(Path dataDirectory) throws IOException {

        this.dataDirectory = dataDirectory;

        Files.createDirectories(dataDirectory);

        studentsFile = dataDirectory.resolve("students.txt");
        coursesFile = dataDirectory.resolve("courses.txt");
        enrollmentsFile = dataDirectory.resolve("enrollments.txt");
        reportFile = dataDirectory.resolve("report.txt");
    }

    public List<Student> loadStudents() throws IOException {

        List<Student> list = new ArrayList<>();

        readLines(studentsFile, (line, number) -> {

            String[] f = fields(line, 3, studentsFile, number);

            try {
                list.add(new Student(
                        positiveInt(f[0]), f[1], f[2]
                ));
            } catch (RuntimeException ex) {
                throw invalid(studentsFile, number, ex.getMessage());
            }
        });

        return list;
    }

    public List<Course> loadCourses() throws IOException {

        List<Course> list = new ArrayList<>();

        readLines(coursesFile, (line, number) -> {

            String[] f = fields(line, 5, coursesFile, number);

            try {
                list.add(new Course(
                        positiveInt(f[0]),
                        f[1],
                        f[2],
                        f[3],
                        positiveInt(f[4])
                ));
            } catch (RuntimeException ex) {
                throw invalid(coursesFile, number, ex.getMessage());
            }
        });

        return list;
    }

    public List<Enrollment> loadEnrollments() throws IOException {

        List<Enrollment> list = new ArrayList<>();

        readLines(enrollmentsFile, (line, number) -> {

            String[] f = fields(line, 4, enrollmentsFile, number);

            try {
                list.add(new Enrollment(
                        positiveInt(f[0]),
                        positiveInt(f[1]),
                        positiveInt(f[2]),
                        EnrollmentStatus.valueOf(f[3])
                ));
            } catch (RuntimeException ex) {
                throw invalid(enrollmentsFile, number, ex.getMessage());
            }
        });

        return list;
    }

    public void saveStudents(List<Student> students) throws IOException {

        writeAtomically(studentsFile, writer -> {

            for (Student s : students) {

                writer.write(
                        s.getId() + "|" +
                                s.getName() + "|" +
                                s.getDepartment()
                );

                writer.newLine();
            }
        });
    }

    public void saveCourses(List<Course> courses) throws IOException {

        writeAtomically(coursesFile, writer -> {

            for (Course c : courses) {

                writer.write(
                        c.getId() + "|" +
                                c.getTitle() + "|" +
                                c.getTrainer() + "|" +
                                c.getBatch() + "|" +
                                c.getCapacity()
                );

                writer.newLine();
            }
        });
    }

    public void saveEnrollments(List<Enrollment> enrollments)
            throws IOException {

        writeAtomically(enrollmentsFile, writer -> {

            for (Enrollment e : enrollments) {

                writer.write(
                        e.getId() + "|" +
                                e.getStudentId() + "|" +
                                e.getCourseId() + "|" +
                                e.getStatus()
                );

                writer.newLine();
            }
        });
    }

    public void saveReport(List<String> lines) throws IOException {

        writeAtomically(reportFile, writer -> {

            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        });
    }

    private interface LineWriter {
        void write(BufferedWriter writer) throws IOException;
    }

    private interface LineReader {
        void accept(String line, int lineNumber) throws IOException;
    }

    private void writeAtomically(Path target, LineWriter action)
            throws IOException {

        Path temp = dataDirectory.resolve(
                target.getFileName().toString() + ".tmp"
        );

        try {

            try (BufferedWriter writer = Files.newBufferedWriter(
                    temp, StandardCharsets.UTF_8)) {

                action.write(writer);
            }

            try {
                Files.move(
                        temp,
                        target,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException ex) {

                Files.move(
                        temp,
                        target,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private void readLines(Path file, LineReader action)
            throws IOException {

        if (!Files.exists(file)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                file, StandardCharsets.UTF_8)) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                if (line.isBlank()) {
                    throw invalid(file, lineNumber, "Blank record");
                }

                action.accept(line, lineNumber);
            }
        }
    }

    private String[] fields(String line, int expected,
                            Path file, int number) throws IOException {

        String[] values = line.split("\\|", -1);

        if (values.length != expected) {
            throw invalid(file, number, "Incorrect field count");
        }

        return values;
    }

    private int positiveInt(String value) {

        int number = Integer.parseInt(value);

        if (number < 1) {
            throw new IllegalArgumentException("Value must be positive");
        }

        return number;
    }

    private IOException invalid(Path file, int line, String message) {

        return new IOException(
                "Invalid data in " + file +
                        " at line " + line + ": " + message
        );
    }
}
