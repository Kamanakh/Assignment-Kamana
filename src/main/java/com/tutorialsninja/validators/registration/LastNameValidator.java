package com.tutorialsninja.validators.registration;

import com.tutorialsninja.pages.GenericFormWrapper;
import com.tutorialsninja.validators.FieldValidator;
import com.tutorialsninja.validators.ValidationResult;

/**
 * Validator for Last Name field
 */
public class LastNameValidator implements FieldValidator {
    private static final String FIELD_NAME = "lastname";
    private static final String EMPTY_ERROR = "Last Name must be between 1 and 32 characters!";

    @Override
    public ValidationResult validate(GenericFormWrapper<?> form, String invalidValue) {
        // Fill all other fields with valid data to isolate lastname validation
        if (form instanceof com.tutorialsninja.pages.RegistrationForm) {
            ((com.tutorialsninja.pages.RegistrationForm) form).fillAllFieldsWithValidData();
        }

        // Override lastname field with invalid value
        form.fillField(FIELD_NAME, invalidValue);
        form.submit();

        var actualError = form.getFieldError(FIELD_NAME).orElse("");

        String expectedError;
        if (invalidValue.isEmpty() || invalidValue.length() > 32) {
            expectedError = EMPTY_ERROR;
        } else {
            expectedError = "";
        }

        boolean isValid = !expectedError.isEmpty() && actualError.equals(expectedError);

        return isValid
            ? ValidationResult.success(FIELD_NAME, invalidValue, expectedError, actualError)
            : ValidationResult.failure(FIELD_NAME, invalidValue, expectedError, actualError);
    }
}
