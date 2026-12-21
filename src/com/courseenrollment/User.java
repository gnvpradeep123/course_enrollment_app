package com.courseenrollment;

public abstract class User {

    private final int id;
    private final String name;

    public User(int id, String name) {
        if (id < 0) {
            throw new IllegalArgumentException("Invalid ID");
        }

        this.id = id;
        this.name = requireText(name, "Name");
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    protected static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be blank");
        }

        String cleaned = value.trim();

        if (cleaned.contains("|") ||
                cleaned.contains("\n") ||
                cleaned.contains("\r")) {
            throw new IllegalArgumentException("Invalid characters");
        }

        return cleaned;
    }

    public abstract void showProfile();
}

