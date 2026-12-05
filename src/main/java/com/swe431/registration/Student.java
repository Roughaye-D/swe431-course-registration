package com.swe431.registration;

import java.util.Set;

public class Student {
    private final String id;
    private StudentStatus status;
    private final Set<String> completedCourses;

    public Student(String id, StudentStatus status, Set<String> completedCourses) {
        this.id = id;
        this.status = status;
        this.completedCourses = completedCourses;
    }

    public String getId() { return id; }
    public StudentStatus getStatus() { return status; }
    public Set<String> getCompletedCourses() { return completedCourses; }
}
