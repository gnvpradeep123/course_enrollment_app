package com.courseenrollment;

import java.io.IOException;
import java.util.*;

public class CourseService {

    private final List<Student> students = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();
    private final List<Enrollment> enrollments = new ArrayList<>();

    private final FileManager fileManager;

    private int nextStudentId = 1;
    private int nextCourseId = 1;
    private int nextEnrollmentId = 1;

    public CourseService(FileManager fileManager) throws IOException {

        this.fileManager = fileManager;

        loadAll();
    }

    private void loadAll() throws IOException {

        List<Student> loadedStudents = fileManager.loadStudents();
        List<Course> loadedCourses = fileManager.loadCourses();
        List<Enrollment> loadedEnrollments =
                fileManager.loadEnrollments();

        ensureUniqueIds(
                loadedStudents.stream().map(Student::getId).toList(),
                "student"
        );

        ensureUniqueIds(
                loadedCourses.stream().map(Course::getId).toList(),
                "course"
        );

        ensureUniqueIds(
                loadedEnrollments.stream().map(Enrollment::getId).toList(),
                "enrollment"
        );

        Set<Integer> studentIds = new HashSet<>();
        Set<Integer> courseIds = new HashSet<>();

        for (Student s : loadedStudents) {
            studentIds.add(s.getId());
        }

        for (Course c : loadedCourses) {
            courseIds.add(c.getId());
        }

        for (Enrollment e : loadedEnrollments) {

            if (!studentIds.contains(e.getStudentId()) ||
                    !courseIds.contains(e.getCourseId())) {

                throw new IOException(
                        "Enrollment refers to missing student or course"
                );
            }
        }

        for (Course c : loadedCourses) {

            if (countActiveIn(loadedEnrollments, c.getId())
                    > c.getCapacity()) {

                throw new IOException(
                        "Course exceeds its capacity"
                );
            }
        }

        for (int i = 0; i < loadedEnrollments.size(); i++) {

            Enrollment a = loadedEnrollments.get(i);

            if (a.getStatus() == EnrollmentStatus.ACTIVE) {

                for (int j = i + 1; j < loadedEnrollments.size(); j++) {

                    Enrollment b = loadedEnrollments.get(j);

                    if (b.getStatus() == EnrollmentStatus.ACTIVE &&
                            a.getStudentId() == b.getStudentId() &&
                            a.getCourseId() == b.getCourseId()) {

                        throw new IOException(
                                "Duplicate active enrollment found"
                        );
                    }
                }
            }
        }

        students.addAll(loadedStudents);
        courses.addAll(loadedCourses);
        enrollments.addAll(loadedEnrollments);

        nextStudentId = nextId(
                students.stream().map(Student::getId).toList()
        );

        nextCourseId = nextId(
                courses.stream().map(Course::getId).toList()
        );

        nextEnrollmentId = nextId(
                enrollments.stream().map(Enrollment::getId).toList()
        );
    }

    private void ensureUniqueIds(List<Integer> ids, String type)
            throws IOException {

        Set<Integer> seen = new HashSet<>();

        for (int id : ids) {

            if (!seen.add(id)) {
                throw new IOException("Duplicate " + type + " ID: " + id);
            }
        }
    }

    private int nextId(List<Integer> ids) {

        return ids.stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0) + 1;
    }

    // Register student
    public Student registerStudent(String name, String department)
            throws IOException {

        Student student = new Student(
                nextStudentId, name, department
        );

        students.add(student);

        try {
            fileManager.saveStudents(students);
        } catch (IOException ex) {
            students.remove(student);
            throw ex;
        }

        nextStudentId++;

        return student;
    }

    // Add course
    public Course addCourse(String title, String trainer,
                            String batch, int capacity)
            throws IOException {

        Course course = new Course(
                nextCourseId, title, trainer, batch, capacity
        );

        courses.add(course);

        try {
            fileManager.saveCourses(courses);
        } catch (IOException ex) {
            courses.remove(course);
            throw ex;
        }

        nextCourseId++;

        return course;
    }

    // Enroll student
    public Enrollment enroll(int studentId, int courseId)
            throws IOException {

        requireStudent(studentId);

        Course course = requireCourse(courseId);

        for (Enrollment e : enrollments) {

            if (e.getStudentId() == studentId &&
                    e.getCourseId() == courseId &&
                    e.getStatus() == EnrollmentStatus.ACTIVE) {

                throw new IllegalArgumentException(
                        "You already have an active enrollment."
                );
            }
        }

        if (countActive(courseId) >= course.getCapacity()) {
            throw new IllegalArgumentException("This course is full.");
        }

        Enrollment enrollment = new Enrollment(
                nextEnrollmentId,
                studentId,
                courseId,
                EnrollmentStatus.ACTIVE
        );

        enrollments.add(enrollment);

        try {
            fileManager.saveEnrollments(enrollments);
        } catch (IOException ex) {
            enrollments.remove(enrollment);
            throw ex;
        }

        nextEnrollmentId++;

        return enrollment;
    }

    // Cancel enrollment
    public Enrollment cancelEnrollment(int studentId, int enrollmentId)
            throws IOException {

        requireStudent(studentId);

        Enrollment target = null;

        for (Enrollment e : enrollments) {

            if (e.getId() == enrollmentId) {
                target = e;
                break;
            }
        }

        if (target == null) {
            throw new IllegalArgumentException("Enrollment ID not found.");
        }

        if (target.getStudentId() != studentId) {
            throw new IllegalArgumentException(
                    "You can cancel only your own enrollment."
            );
        }

        if (target.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "This enrollment is already cancelled."
            );
        }

        target.cancel();

        try {
            fileManager.saveEnrollments(enrollments);
        } catch (IOException ex) {
            target.restoreActive();
            throw ex;
        }

        return target;
    }

    private Student requireStudent(int id) {

        return findStudent(id).orElseThrow(
                () -> new IllegalArgumentException("Student ID not found.")
        );
    }

    private Course requireCourse(int id) {

        return findCourse(id).orElseThrow(
                () -> new IllegalArgumentException("Course ID not found.")
        );
    }

    public Optional<Student> findStudent(int id) {

        return students.stream()
                .filter(s -> s.getId() == id)
                .findFirst();
    }

    public Optional<Course> findCourse(int id) {

        return courses.stream()
                .filter(c -> c.getId() == id)
                .findFirst();
    }

    // Count active enrollments
    public int countActive(int courseId) {

        return countActiveIn(enrollments, courseId);
    }

    private static int countActiveIn(
            List<Enrollment> records, int courseId) {

        int count = 0;

        for (Enrollment e : records) {

            if (e.getCourseId() == courseId &&
                    e.getStatus() == EnrollmentStatus.ACTIVE) {

                count++;
            }
        }

        return count;
    }

    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public List<Enrollment> getEnrollments() {
        return Collections.unmodifiableList(enrollments);
    }

    // Student enrollment history
    public List<Enrollment> getStudentHistory(int studentId) {

        List<Enrollment> history = new ArrayList<>();

        for (Enrollment e : enrollments) {

            if (e.getStudentId() == studentId) {
                history.add(e);
            }
        }

        return history;
    }

    // Generate report
    public List<String> buildReport() {

        int active = 0;
        int cancelled = 0;

        Set<Integer> activeStudentIds = new HashSet<>();

        for (Enrollment e : enrollments) {

            if (e.getStatus() == EnrollmentStatus.ACTIVE) {

                active++;
                activeStudentIds.add(e.getStudentId());

            } else {
                cancelled++;
            }
        }

        List<String> lines = new ArrayList<>();

        lines.add("COURSE ENROLLMENT MANAGEMENT SYSTEM REPORT");
        lines.add("Total students: " + students.size());
        lines.add("Total courses: " + courses.size());
        lines.add("Active enrollments: " + active);
        lines.add("Cancelled enrollments: " + cancelled);

        lines.add(
                "Distinct active students: " + activeStudentIds.size()
        );

        lines.add("COURSE SEAT DETAILS");

        for (Course c : courses) {

            int used = countActive(c.getId());

            lines.add(
                    c.getId() + " | " + c.getTitle() +
                            " | Seats used: " + used +
                            " | Free seats: " + (c.getCapacity() - used)
            );
        }

        return lines;
    }

    public void saveReport() throws IOException {

        fileManager.saveReport(buildReport());
    }
}
