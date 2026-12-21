package com.courseenrollment;

public class Course {

    private static final String[] BATCHES = {
            "Morning", "Afternoon", "Evening"
    };

    private final int id;
    private final String title;
    private final String trainer;
    private final String batch;
    private final int capacity;

    public Course(int id, String title, String trainer,
                  String batch, int capacity) {

        if (id < 1) {
            throw new IllegalArgumentException("Invalid course ID");
        }

        this.id = id;
        this.title = User.requireText(title, "Course title");
        this.trainer = User.requireText(trainer, "Trainer");
        this.batch = validateBatch(batch);

        if (capacity < 1 || capacity > 1000) {
            throw new IllegalArgumentException("Capacity must be 1 to 1000");
        }

        this.capacity = capacity;
    }

    public static String[] getBatches() {
        return BATCHES.clone();
    }

    public static String validateBatch(String value) {

        String batchValue = User.requireText(value, "Batch");

        for (String allowed : BATCHES) {
            if (allowed.equalsIgnoreCase(batchValue)) {
                return allowed;
            }
        }

        throw new IllegalArgumentException("Invalid batch");
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getTrainer() {
        return trainer;
    }

    public String getBatch() {
        return batch;
    }

    public int getCapacity() {
        return capacity;
    }

    public void showDetails(int activeCount) {

        System.out.println(
                id + " | " + title +
                        " | Trainer: " + trainer +
                        " | Batch: " + batch +
                        " | Capacity: " + capacity +
                        " | Enrolled: " + activeCount +
                        " | Free seats: " + (capacity - activeCount)
        );
    }
}

