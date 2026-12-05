package com.swe431.registration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RegistrationSystem {
    private final Map<String, Student> students = new HashMap<>();
    private final Map<String, Course> courses = new HashMap<>();
    private final Map<String, Enrollment> enrollments = new HashMap<>();   // key: studentId + ":" + courseCode

    public void addStudent(Student student) {
        if (!Validator.isValidStudentId(student.getId())) {
            throw new InvalidInputException("Invalid student ID: " + student.getId());
        }
        if (students.containsKey(student.getId())) {
            throw new InvalidInputException("Student already exists: " + student.getId());
        }
        students.put(student.getId(), student);
    }

    public void addCourse(Course course) {
        if (!Validator.isValidCourseCode(course.getCode())) {
            throw new InvalidInputException("Invalid course code: " + course.getCode());
        }
        if (courses.containsKey(course.getCode())) {
            throw new InvalidInputException("Course already exists: " + course.getCode());
        }
        courses.put(course.getCode(), course);
    }

    // Check order: format, active, prerequisites, duplicate, seat available
    public EnrollmentResult enroll(String studentId, String courseCode) {
        if (!Validator.isValidStudentId(studentId)) {
            throw new InvalidInputException("Invalid student ID: " + studentId);
        }
        if (!Validator.isValidCourseCode(courseCode)) {
            throw new InvalidInputException("Invalid course code: " + courseCode);
        }
        Student student = students.get(studentId);
        if (student == null) {
            throw new NotFoundException("Student not found: " + studentId);
        }
        Course course = courses.get(courseCode);
        if (course == null) {
            throw new NotFoundException("Course not found: " + courseCode);
        }
        if (student.getStatus() != StudentStatus.ACTIVE) {
            return EnrollmentResult.REJECTED_INACTIVE;
        }
        if (!student.getCompletedCourses().containsAll(course.getPrerequisites())) {
            return EnrollmentResult.REJECTED_PREREQUISITES;
        }
        if (hasActiveEnrollment(studentId, courseCode)) {
            return EnrollmentResult.REJECTED_DUPLICATE;
        }
        if (!course.isFull()) {
            course.increaseEnrolled();
            enrollments.put(key(studentId, courseCode), new Enrollment(EnrollmentStatus.ENROLLED));
            return EnrollmentResult.ENROLLED;
        }
        course.addToWaitlist(studentId);
        enrollments.put(key(studentId, courseCode), new Enrollment(EnrollmentStatus.WAITLISTED));
        return EnrollmentResult.WAITLISTED;
    }

    public void withdraw(String studentId, String courseCode) {
        if (!Validator.isValidStudentId(studentId)) {
            throw new InvalidInputException("Invalid student ID: " + studentId);
        }
        if (!Validator.isValidCourseCode(courseCode)) {
            throw new InvalidInputException("Invalid course code: " + courseCode);
        }
        findStudent(studentId);
        Course course = findCourse(courseCode);
        Enrollment enrollment = enrollments.get(key(studentId, courseCode));
        if (enrollment == null || enrollment.getStatus() != EnrollmentStatus.ENROLLED) {
            throw new NotEnrolledException("Student " + studentId + " is not enrolled in " + courseCode);
        }
        enrollment.setStatus(EnrollmentStatus.DROPPED);
        course.decreaseEnrolled();
        promoteNext(courseCode);
    }

    // Promotes the first student on the waitlist if a seat is free.
    // Returns the promoted student id, or empty if nobody was promoted.
    public Optional<String> promoteNext(String courseCode) {
        Course course = findCourse(courseCode);
        List<String> waiting = course.getWaitlist();
        if (course.isFull() || waiting.isEmpty()) {
            return Optional.empty();
        }
        String id = waiting.get(0);
        course.removeFromWaitlist(id);
        course.increaseEnrolled();
        enrollments.get(key(id, courseCode)).setStatus(EnrollmentStatus.ENROLLED);
        return Optional.of(id);
    }

    public Optional<EnrollmentStatus> getEnrollmentStatus(String studentId, String courseCode) {
        Enrollment enrollment = enrollments.get(key(studentId, courseCode));
        if (enrollment == null) {
            return Optional.empty();
        }
        return Optional.of(enrollment.getStatus());
    }

    public int getEnrolledCount(String courseCode) {
        return findCourse(courseCode).getEnrolledCount();
    }

    public int getAvailableSeats(String courseCode) {
        return findCourse(courseCode).getAvailableSeats();
    }

    public List<String> getWaitlist(String courseCode) {
        return findCourse(courseCode).getWaitlist();
    }

    // ---- helpers ----

    private String key(String studentId, String courseCode) {
        return studentId + ":" + courseCode;
    }

    private boolean hasActiveEnrollment(String studentId, String courseCode) {
        Enrollment enrollment = enrollments.get(key(studentId, courseCode));
        if (enrollment == null) {
            return false;
        }
        return enrollment.getStatus() != EnrollmentStatus.DROPPED;
    }

    private Student findStudent(String studentId) {
        Student student = students.get(studentId);
        if (student == null) {
            throw new NotFoundException("Student not found: " + studentId);
        }
        return student;
    }

    private Course findCourse(String courseCode) {
        Course course = courses.get(courseCode);
        if (course == null) {
            throw new NotFoundException("Course not found: " + courseCode);
        }
        return course;
    }
}
