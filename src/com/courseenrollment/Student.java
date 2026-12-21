package com.courseenrollment;

public class Student extends User {

    private final String department;

    public Student(int id, String name, String department) {
        super(id, name);
        this.department = requireText(department, "Department");
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public void showProfile() {
        System.out.println("Student ID: " + getId());
        System.out.println("Student Name: " + getName());
        System.out.println("Department: " + department);
    }
}

