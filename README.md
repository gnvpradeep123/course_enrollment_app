# Course Enrollment Management System

A console-based standalone Java application developed to manage courses, student information, and course enrollment activities. This project demonstrates the practical implementation of Core Java concepts, Object-Oriented Programming principles, Collections Framework, and File Handling.

## Project Overview

The Course Enrollment Management System allows students and administrators to manage course-related activities through a menu-driven console interface.

Students can register, view available courses, enroll in courses, cancel enrollments, and view their enrollment history. Administrators can manage courses, view student details, and monitor enrollment records.

## Technologies Used

- **Programming Language:** Java
- **Java Version:** Java 21
- **Application Type:** Console-Based Standalone Application
- **IDE:** Eclipse / IntelliJ IDEA / VS Code
- **Build Tool:** Not Applicable
- **Data Storage:** Text Files

## Concepts Covered

- Java Fundamentals
- Object-Oriented Programming
- Classes and Objects
- Encapsulation
- Inheritance
- Polymorphism
- Abstraction
- Constructors and Methods
- Collections Framework
- ArrayList and HashSet
- Enum
- Exception Handling
- File Handling
- CRUD Operations

## Features

1. Student registration.
2. Admin operations.
3. Add and manage courses.
4. View all available courses.
5. Search for courses.
6. Enroll in courses.
7. Prevent duplicate course enrollments.
8. Check course enrollment capacity.
9. Cancel course enrollment.
10. View student enrollment history.
11. View all enrollment records.
12. Generate enrollment reports.
13. Store and retrieve information using file handling.

## Project Structure

```text
CourseEnrollmentManagementSystem/
│
├── src/
│   └── com/
│       └── courseenrollment/
│           ├── User.java
│           ├── Admin.java
│           ├── Student.java
│           ├── Course.java
│           ├── Enrollment.java
│           ├── EnrollmentStatus.java
│           ├── CourseService.java
│           ├── FileManager.java
│           └── Main.java
│
├── data/
│   ├── students.txt
│   ├── courses.txt
│   ├── enrollments.txt
│   └── report.txt
│
├── README.md
└── .gitignore
```

## Prerequisites

Make sure the following software is installed:

- Java Development Kit (JDK) 21 or above
- Any Java IDE or a text editor
- Git (optional, for version control)

## How to Run the Project

### Step 1: Clone the Repository

```bash
git clone https://github.com/gnvpradeep123/CourseEnrollmentManagementSystem.git
```

### Step 2: Navigate to the Project Directory

```bash
cd CourseEnrollmentManagementSystem
```

### Step 3: Compile the Java Files

```bash
javac -d out src/com/courseenrollment/*.java
```

### Step 4: Execute the Application

```bash
java -cp out com.courseenrollment.Main
```

## Sample Application Output

```text
=============================================
     COURSE ENROLLMENT MANAGEMENT SYSTEM
=============================================

1. Admin Login
2. Student Registration
3. Student Login
4. Exit

Enter your choice: 2

Enter Student ID: 101
Enter Student Name: Rahul
Enter Email: rahul@gmail.com

Student registered successfully!


-----  STUDENT MENU -----

1. View Available Courses
2. Enroll in a Course
3. Cancel Enrollment
4. View Enrollment History
5. Logout

Enter your choice: 1

---------- AVAILABLE COURSES ----------
Course ID   : C101
Course Name : Java Programming
Duration    : 3 Months
Capacity    : 30

Course ID   : C102
Course Name : Python Programming
Duration    : 2 Months
Capacity    : 25

Enter your choice: 2

Enter Course ID: C101

Course enrolled successfully!

Enter your choice: 4

---------- ENROLLMENT HISTORY ----------

Student ID  : 101
Course ID   : C101
Course Name : Java Programming
Status      : ENROLLED

Thank you for using the application!

```

## Learning Outcomes

After studying and implementing this project, learners will be able to:

- Understand how to develop standalone Java applications.
- Apply Object-Oriented Programming concepts.
- Design applications using multiple Java classes.
- Implement inheritance, abstraction, and polymorphism.
- Work with Java Collections Framework.
- Manage student and course enrollment records.
- Perform CRUD operations using Java.
- Implement exception handling and file operations.
- Develop menu-driven applications using Core Java.

## Future Enhancements

- Integrate MySQL using JDBC.
- Implement secure admin and student authentication.
- Develop a graphical user interface using Java Swing or JavaFX.
- Convert the application into a web application using Servlets and JSP.
- Develop a responsive frontend using HTML, CSS, JavaScript, and Bootstrap.
- Implement email notifications for course enrollment.
- Generate downloadable enrollment reports.

## Author

**Gunji Naga Venkata Pradeep**

- GitHub: https://github.com/gnvpradeep123

## License

This project is available for educational and learning purposes.
