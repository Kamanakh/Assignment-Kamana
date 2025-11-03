package com.tutorialsninja.validators;

/**
 * Record to hold validation result
 * Uses Java 17 record feature for immutable data carrier
 */
public record ValidationResult(
    String fieldName,
    String invalidValue,
    String expectedError,
    String actualError,
    boolean isValid
) {
    public ValidationResult {
        // Compact constructor for validation if needed
        if (fieldName == null || fieldName.isBlank()) {
            throw new IllegalArgumentException("Field name cannot be null or blank");
        }
    }

    public static ValidationResult success(String fieldName, String value, String expectedError, String actualError) {
        return new ValidationResult(fieldName, value, expectedError, actualError, true);
    }

    public static ValidationResult failure(String fieldName, String value, String expectedError, String actualError) {
        return new ValidationResult(fieldName, value, expectedError, actualError, false);
    }
}
