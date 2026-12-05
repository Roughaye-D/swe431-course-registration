package com.swe431.registration;

import java.util.Set;

public class Course {
    private final String code;
    private final int capacity;
    private final Set<String> prerequisites;

    public Course(String code, int capacity, Set<String> prerequisites) {
        this.code = code;
        this.capacity = capacity;
        this.prerequisites = prerequisites;
    }

    public String getCode() { return code; }
    public int getCapacity() { return capacity; }
    public Set<String> getPrerequisites() { return prerequisites; }
}
