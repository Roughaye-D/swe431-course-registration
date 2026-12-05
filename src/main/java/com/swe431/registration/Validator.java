package com.swe431.registration;

public class Validator {

    // exactly 9 digits
    public static boolean isValidStudentId(String id) {
        return id != null && id.matches("[0-9]{9}");
    }

    // 2-4 uppercase letters followed by 3 digits
    public static boolean isValidCourseCode(String code) {
        return code != null && code.matches("[A-Z]{2,4}[0-9]{3}");
    }
}
