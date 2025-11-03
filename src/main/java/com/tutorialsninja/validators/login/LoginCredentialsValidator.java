package com.tutorialsninja.validators.login;

import com.tutorialsninja.pages.GenericFormWrapper;
import com.tutorialsninja.validators.FieldValidator;
import com.tutorialsninja.validators.ValidationResult;

/**
 * Validator for login credentials
 */
public class LoginCredentialsValidator implements FieldValidator {
    private static final String FIELD_NAME = "login";
    private static final String INVALID_CREDENTIALS_ERROR = "Warning: No match for E-Mail Address and/or Password.";

    @Override
    public ValidationResult validate(GenericFormWrapper<?> form, String invalidValue) {
        // The invalidValue contains the scenario (e.g., "invalid_email", "invalid_password", "both_invalid")
        String email = "invalid@test.com";
        String password = "wrongpassword";

        switch (invalidValue) {
            case "invalid_email" -> email = "nonexistent@test.com";
            case "invalid_password" -> {
                email = "test@test.com"; // Assuming this might be valid
                password = "wrongpass123";
            }
            case "both_invalid" -> {
                email = "wrong@test.com";
                password = "wrongpass";
            }
            case "empty_email" -> email = "";
            case "empty_password" -> password = "";
            case "both_empty" -> {
                email = "";
                password = "";
            }
        }

        form.fillField("email", email);
        form.fillField("password", password);
        form.submit();

        var actualError = form.getGeneralError().orElse("");

        String expectedError = INVALID_CREDENTIALS_ERROR;

        boolean isValid = actualError.contains(expectedError);

        return isValid
            ? ValidationResult.success(FIELD_NAME, invalidValue, expectedError, actualError)
            : ValidationResult.failure(FIELD_NAME, invalidValue, expectedError, actualError);
    }
}
