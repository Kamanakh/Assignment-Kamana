package com.tutorialsninja.validators;

import com.tutorialsninja.pages.GenericFormWrapper;

/**
 * Strategy interface for field validation
 * Implementations will define specific validation logic for different fields
 */
@FunctionalInterface
public interface FieldValidator {
    /**
     * Validate a field with invalid data and verify error message
     *
     * @param form The form instance
     * @param invalidValue The invalid value to test
     * @return ValidationResult containing the validation outcome
     */
    ValidationResult validate(GenericFormWrapper<?> form, String invalidValue);
}
