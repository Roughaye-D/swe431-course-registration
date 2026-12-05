package com.swe431.registration;

public class Enrollment {
    private EnrollmentStatus status;

    public Enrollment(EnrollmentStatus status) { this.status = status; }

    public EnrollmentStatus getStatus() { return status; }
    public void setStatus(EnrollmentStatus status) { this.status = status; }
}
