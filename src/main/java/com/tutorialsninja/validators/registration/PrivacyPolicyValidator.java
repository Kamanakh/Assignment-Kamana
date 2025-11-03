package com.tutorialsninja.validators.registration;

import com.tutorialsninja.pages.GenericFormWrapper;
import com.tutorialsninja.validators.FieldValidator;
import com.tutorialsninja.validators.ValidationResult;

/**
 * Validator for Privacy Policy checkbox
 */
public class PrivacyPolicyValidator implements FieldValidator {
    private static final String FIELD_NAME = "agree";
    private static final String NOT_AGREED_ERROR = "Warning: You must agree to the Privacy Policy!";

    @Override
    public ValidationResult validate(GenericFormWrapper<?> form, String invalidValue) {
        // Fill all fields with valid data except the privacy policy checkbox
        if (form instanceof com.tutorialsninja.pages.RegistrationForm) {
            var regForm = (com.tutorialsninja.pages.RegistrationForm) form;
            regForm.fillField("firstname", "John")
                .fillField("lastname", "Doe")
                .fillField("email", "test" + System.currentTimeMillis() + "@example.com")
                .fillField("telephone", "1234567890")
                .fillField("password", "ValidPass123")
                .fillField("confirm", "ValidPass123")
                .selectRadioOption("newsletter", "No");
        }

        form.submit();

        var actualError = form.getGeneralError().orElse("");

        String expectedError = NOT_AGREED_ERROR;

        boolean isValid = actualError.contains(expectedError);

        return isValid
            ? ValidationResult.success(FIELD_NAME, invalidValue, expectedError, actualError)
            : ValidationResult.failure(FIELD_NAME, invalidValue, expectedError, actualError);
    }
}
