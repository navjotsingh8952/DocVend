package com.projects.docvend.common;


import java.util.List;

public class Constants {
    public static String name, email;

    // Method to get the enum value from a string
    public static UserType getUserTypeFromString(String userTypeString) {
        try {
            // Convert the string to the corresponding enum constant
            return UserType.valueOf(userTypeString.toUpperCase()); // Ensures case insensitivity
        } catch (IllegalArgumentException e) {
            // Handle the case where the string does not match any enum constants
            return null; // or throw an exception, depending on your use case
        }
    }

    public enum UserType {
        DOCTOR, PATIENT
    }
    public static List<Appointment> appointmentList;
}
