package com.tutorialsninja.validators.registration;

import com.tutorialsninja.pages.GenericFormWrapper;
import com.tutorialsninja.validators.FieldValidator;
import com.tutorialsninja.validators.ValidationResult;

/**
 * Validator for Password field
 */
public class PasswordValidator implements FieldValidator {
    private static final String FIELD_NAME = "password";
    private static final String LENGTH_ERROR = "Password must be between 4 and 20 characters!";

    @Override
    public ValidationResult validate(GenericFormWrapper<?> form, String invalidValue) {
        // Fill all other fields with valid data to isolate password validation
        if (form instanceof com.tutorialsninja.pages.RegistrationForm) {
            ((com.tutorialsninja.pages.RegistrationForm) form).fillAllFieldsWithValidData();
        }

        // Override password field with invalid value
        form.fillFieldWithoutHtml5Validation(FIELD_NAME, invalidValue);
        form.submit();

        var actualError = form.getFieldError(FIELD_NAME).orElse("");

        String expectedError;
        if (invalidValue.isEmpty() || invalidValue.length() < 4 || invalidValue.length() > 20) {
            expectedError = LENGTH_ERROR;
        } else {
            expectedError = "";
        }

        boolean isValid = !expectedError.isEmpty() && actualError.equals(expectedError);

        return isValid
            ? ValidationResult.success(FIELD_NAME, invalidValue, expectedError, actualError)
            : ValidationResult.failure(FIELD_NAME, invalidValue, expectedError, actualError);
    }
}
