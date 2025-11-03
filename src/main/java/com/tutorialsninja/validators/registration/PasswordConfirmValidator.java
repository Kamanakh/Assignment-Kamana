package com.tutorialsninja.validators.registration;

import com.tutorialsninja.pages.GenericFormWrapper;
import com.tutorialsninja.validators.FieldValidator;
import com.tutorialsninja.validators.ValidationResult;

/**
 * Validator for Password Confirm field
 */
public class PasswordConfirmValidator implements FieldValidator {
    private static final String FIELD_NAME = "confirm";
    private static final String MISMATCH_ERROR = "Password confirmation does not match password!";

    @Override
    public ValidationResult validate(GenericFormWrapper<?> form, String invalidValue) {
        // Fill all other fields with valid data to isolate confirm validation
        if (form instanceof com.tutorialsninja.pages.RegistrationForm) {
            ((com.tutorialsninja.pages.RegistrationForm) form).fillAllFieldsWithValidData();
        }

        // Set password to a known value
        form.fillField("password", "ValidPass123");
        form.fillField(FIELD_NAME, invalidValue);
        form.submit();

        var actualError = form.getFieldError(FIELD_NAME).orElse("");

        String expectedError;
        if (invalidValue.isEmpty() || !invalidValue.equals("ValidPass123")) {
            expectedError = MISMATCH_ERROR;
        } else {
            expectedError = ""; // This would match, so no error
        }

        boolean isValid = !expectedError.isEmpty() && actualError.equals(expectedError);

        return isValid
            ? ValidationResult.success(FIELD_NAME, invalidValue, expectedError, actualError)
            : ValidationResult.failure(FIELD_NAME, invalidValue, expectedError, actualError);
    }
}
