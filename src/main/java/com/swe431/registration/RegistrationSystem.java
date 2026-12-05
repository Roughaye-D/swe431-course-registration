package com.swe431.registration;

import java.util.List;
import java.util.Optional;

public class RegistrationSystem {

    public void addStudent(Student student) {
        throw new UnsupportedOperationException("TODO");
    }

    public void addCourse(Course course) {
        throw new UnsupportedOperationException("TODO");
    }

    // Check order: format (BR01, BR02), existence (BR03), active (BR04),
    // prerequisites (BR05), duplicate (BR06), seat available (BR07-BR09)
    public EnrollmentResult enroll(String studentId, String courseCode) {
        throw new UnsupportedOperationException("TODO");
    }

    // BR10, BR11
    public void withdraw(String studentId, String courseCode) {
        throw new UnsupportedOperationException("TODO");
    }

    // BR12-BR15: returns the promoted student id, or empty if nobody was promoted
    public Optional<String> promoteNext(String courseCode) {
        throw new UnsupportedOperationException("TODO");
    }

    public Optional<EnrollmentStatus> getEnrollmentStatus(String studentId, String courseCode) {
        throw new UnsupportedOperationException("TODO");
    }

    public int getEnrolledCount(String courseCode) {
        throw new UnsupportedOperationException("TODO");
    }

    public int getAvailableSeats(String courseCode) {
        throw new UnsupportedOperationException("TODO");
    }

    public List<String> getWaitlist(String courseCode) {
        throw new UnsupportedOperationException("TODO");
    }
}
