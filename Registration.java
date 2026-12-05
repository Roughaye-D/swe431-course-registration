package course;

import java.util.*;

public final class Registration {
    public enum Outcome { INACTIVE, MISSING_PREREQUISITES, DUPLICATE, ENROLLED, WAITLISTED }
    public enum Withdrawal { WITHDRAWN, WAITLIST_LEFT, NOT_REGISTERED }

    private record Student(boolean active, Set<String> completed) {}

    private static final class Offering {
        final int capacity;
        final Set<String> prerequisites;
        final Set<String> enrolled = new LinkedHashSet<>();
        final Deque<String> waitlist = new ArrayDeque<>();

        Offering(int capacity, Set<String> prerequisites) {
            this.capacity = capacity;
            this.prerequisites = prerequisites;
        }
    }

    private final Map<String, Student> students = new HashMap<>();
    private final Map<String, Offering> courses = new HashMap<>();

    public void addStudent(String id, boolean active, Set<String> completed) {
        requireFormat(id, "ST-[0-9]{4}", "student ID");
        if (students.putIfAbsent(id, new Student(active, courseCodes(completed))) != null) {
            throw new IllegalArgumentException("Duplicate student: " + id);
        }
    }

    public void addCourse(String code, int capacity, Set<String> prerequisites) {
        requireFormat(code, "CR-[0-9]{3}", "course code");
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        if (courses.putIfAbsent(code, new Offering(capacity, courseCodes(prerequisites))) != null) {
            throw new IllegalArgumentException("Duplicate course: " + code);
        }
    }

    public Outcome enroll(String id, String code) {
        Student student = student(id);
        Offering course = course(code);
        Outcome outcome = decide(student, course, id);
        switch (outcome) {
            case ENROLLED -> course.enrolled.add(id);
            case WAITLISTED -> course.waitlist.addLast(id);
            default -> { }
        }
        return outcome;
    }

    private Outcome decide(Student student, Offering course, String id) {
        if (!student.active()) {
            return Outcome.INACTIVE;
        }
        if (!student.completed().containsAll(course.prerequisites)) {
            return Outcome.MISSING_PREREQUISITES;
        }
        if (alreadyRegistered(course, id)) {
            return Outcome.DUPLICATE;
        }
        if (course.enrolled.size() >= course.capacity) {
            return Outcome.WAITLISTED;
        }
        return Outcome.ENROLLED;
    }

    private boolean alreadyRegistered(Offering course, String id) {
        return course.enrolled.contains(id) || course.waitlist.contains(id);
    }

    public Withdrawal withdraw(String id, String code) {
        student(id);
        Offering course = course(code);
        if (course.enrolled.remove(id)) {
            if (!course.waitlist.isEmpty()) {
                course.enrolled.add(course.waitlist.removeFirst());
            }
            return Withdrawal.WITHDRAWN;
        }
        if (course.waitlist.remove(id)) {
            return Withdrawal.WAITLIST_LEFT;
        }
        return Withdrawal.NOT_REGISTERED;
    }

    public Set<String> enrolled(String code) {
        return Set.copyOf(course(code).enrolled);
    }

    public List<String> waitlist(String code) {
        return List.copyOf(course(code).waitlist);
    }

    private Student student(String id) {
        requireFormat(id, "ST-[0-9]{4}", "student ID");
        Student student = students.get(id);
        if (student == null) {
            throw new IllegalArgumentException("Unknown student: " + id);
        }
        return student;
    }

    private Offering course(String code) {
        requireFormat(code, "CR-[0-9]{3}", "course code");
        Offering course = courses.get(code);
        if (course == null) {
            throw new IllegalArgumentException("Unknown course: " + code);
        }
        return course;
    }

    private static Set<String> courseCodes(Set<String> codes) {
        Set<String> copy = Set.copyOf(codes);
        for (String code : copy) {
            requireFormat(code, "CR-[0-9]{3}", "course code");
        }
        return copy;
    }

    private static void requireFormat(String value, String pattern, String field) {
        if (value == null || !value.matches(pattern)) {
            throw new IllegalArgumentException("Invalid " + field + ": " + value);
        }
    }
}
