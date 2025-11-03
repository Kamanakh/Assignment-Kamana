package com.tutorialsninja.validators.registration;

import com.tutorialsninja.pages.GenericFormWrapper;
import com.tutorialsninja.validators.FieldValidator;
import com.tutorialsninja.validators.ValidationResult;

/**
 * Validator for Email field
 */
public class EmailValidator implements FieldValidator {
    private static final String FIELD_NAME = "email";
    private static final String INVALID_FORMAT_ERROR = "E-Mail Address does not appear to be valid!";
    private static final String EMPTY_ERROR = "E-Mail Address does not appear to be valid!";

    @Override
    public ValidationResult validate(GenericFormWrapper<?> form, String invalidValue) {
        // Fill all other fields with valid data to isolate email validation
        if (form instanceof com.tutorialsninja.pages.RegistrationForm) {
            ((com.tutorialsninja.pages.RegistrationForm) form).fillAllFieldsWithValidData();
        }

        // Override email field with invalid value
        form.fillFieldWithoutHtml5Validation(FIELD_NAME, invalidValue);
        form.submit();

        var actualError = form.getFieldError(FIELD_NAME).orElse("");

        String expectedError;
        if (invalidValue.isEmpty()) {
            expectedError = EMPTY_ERROR;
        } else if (!invalidValue.contains("@") || !invalidValue.contains(".") ||
                   invalidValue.equals("test@") || invalidValue.equals("@test.com") ||
                   invalidValue.equals("invalid.email")) {
            expectedError = INVALID_FORMAT_ERROR;
        } else {
            expectedError = "";
        }

        boolean isValid = !expectedError.isEmpty() && actualError.equals(expectedError);

        return isValid
            ? ValidationResult.success(FIELD_NAME, invalidValue, expectedError, actualError)
            : ValidationResult.failure(FIELD_NAME, invalidValue, expectedError, actualError);
    }
}
