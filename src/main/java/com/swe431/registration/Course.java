package com.swe431.registration;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;

public class Course {
    private final String code;
    private final int capacity;
    private final int credits;
    private final Set<String> prerequisites;
    private int enrolledCount = 0;
    private final LinkedList<String> waitlist = new LinkedList<>();

    public static final int DEFAULT_CREDITS = 3;

    public Course(String code, int capacity, Set<String> prerequisites) {
        this(code, capacity, DEFAULT_CREDITS, prerequisites);
    }

    public Course(String code, int capacity, int credits, Set<String> prerequisites) {
        this.code = code;
        this.capacity = capacity;
        this.credits = credits;
        this.prerequisites = prerequisites;
    }

    public String getCode() { return code; }
    public int getCredits() { return credits; }
    public Set<String> getPrerequisites() { return prerequisites; }
    public int getEnrolledCount() { return enrolledCount; }
    public int getAvailableSeats() { return capacity - enrolledCount; }
    public List<String> getWaitlist() { return new LinkedList<>(waitlist); }

    boolean isFull() { return enrolledCount >= capacity; }
    void increaseEnrolled() { enrolledCount++; }
    void decreaseEnrolled() { enrolledCount--; }
    void addToWaitlist(String studentId) { waitlist.addLast(studentId); }
    void removeFromWaitlist(String studentId) { waitlist.remove(studentId); }
}
