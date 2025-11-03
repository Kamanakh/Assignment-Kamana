package com.tutorialsninja.validators.registration;

import com.tutorialsninja.pages.GenericFormWrapper;
import com.tutorialsninja.validators.FieldValidator;
import com.tutorialsninja.validators.ValidationResult;

/**
 * Validator for First Name field
 * Tests various invalid scenarios
 */
public class FirstNameValidator implements FieldValidator {
    private static final String FIELD_NAME = "firstname";
    private static final String EMPTY_ERROR = "First Name must be between 1 and 32 characters!";

    @Override
    public ValidationResult validate(GenericFormWrapper<?> form, String invalidValue) {
        // Fill all other fields with valid data to isolate firstname validation
        if (form instanceof com.tutorialsninja.pages.RegistrationForm) {
            ((com.tutorialsninja.pages.RegistrationForm) form).fillAllFieldsWithValidData();
        }

        // Override firstname field with invalid value
        form.fillField(FIELD_NAME, invalidValue);
        form.submit();

        var actualError = form.getFieldError(FIELD_NAME).orElse("");

        // Determine expected error based on invalid value
        String expectedError;
        if (invalidValue.isEmpty() || invalidValue.length() > 32) {
            expectedError = EMPTY_ERROR;
        } else {
            expectedError = "";
        }

        // Validate that actual error matches expected
        boolean isValid = !expectedError.isEmpty() && actualError.equals(expectedError);

        return isValid
            ? ValidationResult.success(FIELD_NAME, invalidValue, expectedError, actualError)
            : ValidationResult.failure(FIELD_NAME, invalidValue, expectedError, actualError);
    }
}
