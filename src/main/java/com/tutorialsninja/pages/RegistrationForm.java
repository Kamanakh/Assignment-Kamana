package com.tutorialsninja.pages;

import com.tutorialsninja.validators.registration.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.Map;


public class RegistrationForm extends GenericFormWrapper<RegistrationForm> {
    private static final String URL = "https://tutorialsninja.com/demo/index.php?route=account/register";

    // Field locators using enhanced switch for cleaner code
    private static final Map<String, By> FIELD_LOCATORS = Map.ofEntries(
        Map.entry("firstname", By.id("input-firstname")),
        Map.entry("lastname", By.id("input-lastname")),
        Map.entry("email", By.id("input-email")),
        Map.entry("telephone", By.id("input-telephone")),
        Map.entry("password", By.id("input-password")),
        Map.entry("confirm", By.id("input-confirm"))
    );

    private static final Map<String, By> ELEMENT_LOCATORS = Map.ofEntries(
        Map.entry("agree", By.name("agree")),
        Map.entry("submit", By.cssSelector("input[type='submit'][value='Continue']"))
    );

    public RegistrationForm(WebDriver driver) {
        super(driver);
    }

    @Override
    protected void initializeValidators() {
        validators.put("firstname", new FirstNameValidator());
        validators.put("lastname", new LastNameValidator());
        validators.put("email", new EmailValidator());
        validators.put("telephone", new TelephoneValidator());
        validators.put("password", new PasswordValidator());
        validators.put("confirm", new PasswordConfirmValidator());
        validators.put("agree", new PrivacyPolicyValidator());
    }

    /**
     * Navigate to registration page
     */
    public RegistrationForm navigateTo() {
        driver.get(URL);
        return this;
    }

    /**
     * Fill all fields with valid data for testing (helper for validators)
     */
    public RegistrationForm fillAllFieldsWithValidData() {
        return fillField("firstname", "John")
            .fillField("lastname", "Doe")
            .fillField("email", "test" + System.currentTimeMillis() + "@example.com")
            .fillField("telephone", "1234567890")
            .fillField("password", "ValidPass123")
            .fillField("confirm", "ValidPass123")
            .selectRadioOption("newsletter", "No")
            .clickElement("agree");
    }

    /**
     * Register with valid data
     */
    public RegistrationForm registerWithValidData(
        String firstName,
        String lastName,
        String email,
        String telephone,
        String password
    ) {
        return fillField("firstname", firstName)
            .fillField("lastname", lastName)
            .fillField("email", email)
            .fillField("telephone", telephone)
            .fillField("password", password)
            .fillField("confirm", password)
            .selectRadioOption("newsletter", "No")
            .clickElement("agree");
    }

    /**
     * Check if account creation was successful
     */
    public boolean isAccountCreated() {
        try {
            var successElement = waitForElement(By.cssSelector("div#content h1"));
            return successElement.getText().equals("Your Account Has Been Created!");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get all field names for validation testing
     */
    public List<String> getAllValidatableFields() {
        return List.of("firstname", "lastname", "email", "telephone", "password", "confirm", "agree");
    }

    @Override
    protected By getFieldLocator(String fieldName) {
        return FIELD_LOCATORS.getOrDefault(fieldName, By.id("input-" + fieldName));
    }

    @Override
    protected By getElementLocator(String elementName) {
        return ELEMENT_LOCATORS.getOrDefault(elementName, By.name(elementName));
    }

    @Override
    protected By getRadioLocator(String radioGroupName, String option) {
        // Using enhanced switch with yield
        return switch (option.toLowerCase()) {
            case "yes" -> By.cssSelector("input[name='newsletter'][value='1']");
            case "no" -> By.cssSelector("input[name='newsletter'][value='0']");
            default -> throw new IllegalArgumentException("Unknown radio option: " + option);
        };
    }

    @Override
    protected By getSubmitButtonLocator() {
        return By.cssSelector("input[type='submit'][value='Continue']");
    }

    @Override
    protected By getErrorLocator(String fieldName) {
        // Error messages appear in sibling div with class 'text-danger'
        return By.xpath("//input[@id='input-" + fieldName + "']/following-sibling::div[@class='text-danger']");
    }

    @Override
    protected By getGeneralErrorLocator() {
        return By.cssSelector("div.alert.alert-danger");
    }
}
