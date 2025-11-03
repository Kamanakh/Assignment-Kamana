package com.tutorialsninja.steps;

import com.tutorialsninja.pages.RegistrationForm;
import com.tutorialsninja.utils.DriverManager;
import com.tutorialsninja.validators.ValidationResult;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.datatable.DataTable;

import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;


public class RegistrationSteps {
    private RegistrationForm registrationForm;
    private Map<String, String> registrationData;
    private List<ValidationResult> validationResults;

    @Given("I am on the registration page")
    public void iAmOnTheRegistrationPage() {
        registrationForm = new RegistrationForm(DriverManager.getDriver());
        registrationForm.navigateTo();
    }

    @When("I fill in the registration form with valid data")
    public void iFillInTheRegistrationFormWithValidData(DataTable dataTable) {
        registrationData = dataTable.asMap(String.class, String.class);

        // Generate unique email using timestamp to avoid conflicts
        String email = registrationData.get("email");
        String uniqueEmail = email.replace("@", "+" + System.currentTimeMillis() + "@");

        registrationForm.registerWithValidData(
            registrationData.get("firstName"),
            registrationData.get("lastName"),
            uniqueEmail,
            registrationData.get("telephone"),
            registrationData.get("password")
        );
    }

    @When("I agree to the privacy policy")
    public void iAgreeToThePrivacyPolicy() {
        // Already handled in registerWithValidData method
    }

    @When("I do not agree to the privacy policy")
    public void iDoNotAgreeToThePrivacyPolicy() {
        // The registerWithValidData already clicked agree, so we need to unclick it
        // Click the checkbox again to uncheck it (if it was checked)
        try {
            var agreeCheckbox = DriverManager.getDriver().findElement(
                org.openqa.selenium.By.name("agree")
            );
            if (agreeCheckbox.isSelected()) {
                agreeCheckbox.click(); // Uncheck it
            }
        } catch (Exception e) {
            // Checkbox might not be found or not checked, that's fine
        }
    }

    @When("I submit the registration form")
    public void iSubmitTheRegistrationForm() {
        registrationForm.submit();
    }

    @Then("I should see the account created confirmation page")
    public void iShouldSeeTheAccountCreatedConfirmationPage() {
        assertTrue(
            registrationForm.isAccountCreated(),
            "Account creation confirmation page should be displayed"
        );
    }

    /**
     * Code-driven validation testing using Strategy pattern
     * This method tests ALL field validations without manual step definitions for each field
     */
    @When("I test all field validations with invalid data")
    public void iTestAllFieldValidationsWithInvalidData() {
        validationResults = new ArrayList<>();

        // Define invalid test data for each field using Java 17 Map.of and streams
        var fieldTestData = Map.ofEntries(
            Map.entry("firstname", List.of("", "A".repeat(33))),
            Map.entry("lastname", List.of("", "B".repeat(33))),
            Map.entry("email", List.of("", "invalid.email", "test@", "@test.com", "test")),
            Map.entry("telephone", List.of("", "12", "1".repeat(33))),
            Map.entry("password", List.of("", "123")),
            Map.entry("confirm", List.of("", "DifferentPass123", "WrongConfirm")),
            Map.entry("agree", List.of("not_agreed"))
        );

        // Use streams to process all field validations in a functional style
        validationResults = fieldTestData.entrySet().stream()
            .flatMap(entry -> {
                String fieldName = entry.getKey();
                List<String> invalidValues = entry.getValue();

                return invalidValues.stream()
                    .map(invalidValue -> {
                        // Navigate back to registration page for each test
                        registrationForm.navigateTo();

                        // Perform validation using the Strategy pattern
                        ValidationResult result = registrationForm.validateField(fieldName, invalidValue);

                        return result;
                    });
            })
            .collect(Collectors.toList());
    }

    @Then("all field validation errors should be displayed correctly")
    public void allFieldValidationErrorsShouldBeDisplayedCorrectly() {
        // Group results by field using streams
        var resultsByField = validationResults.stream()
            .collect(Collectors.groupingBy(ValidationResult::fieldName));

        // Verify all validations passed using enhanced for-each
        var failedValidations = validationResults.stream()
            .filter(result -> !result.isValid())
            .toList();

        if (!failedValidations.isEmpty()) {
            String errorMessage = failedValidations.stream()
                .map(result -> String.format(
                    "Field '%s' with value '%s': Expected '%s' but got '%s'",
                    result.fieldName(),
                    result.invalidValue(),
                    result.expectedError(),
                    result.actualError()
                ))
                .collect(Collectors.joining("\n"));

            fail("Some validations failed:\n" + errorMessage);
        }

        // Assert that we tested all expected fields
        var expectedFields = Set.of("firstname", "lastname", "email", "telephone", "password", "confirm", "agree");
        assertEquals(
            expectedFields,
            resultsByField.keySet(),
            "All expected fields should have been validated"
        );
    }

    @Then("I should see the privacy policy error message")
    public void iShouldSeeThePrivacyPolicyErrorMessage() {
        var errorMessage = registrationForm.getGeneralError();
        assertTrue(
            errorMessage.isPresent(),
            "Privacy policy error message should be displayed"
        );
        assertTrue(
            errorMessage.get().contains("Privacy Policy"),
            "Error message should mention Privacy Policy"
        );
    }
}
