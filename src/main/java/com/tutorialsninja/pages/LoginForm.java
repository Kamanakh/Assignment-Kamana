package com.tutorialsninja.pages;

import com.tutorialsninja.validators.login.LoginCredentialsValidator;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.Map;


public class LoginForm extends GenericFormWrapper<LoginForm> {
    private static final String URL = "https://tutorialsninja.com/demo/index.php?route=account/login";

    private static final Map<String, By> FIELD_LOCATORS = Map.of(
        "email", By.id("input-email"),
        "password", By.id("input-password")
    );

    private static final Map<String, By> ELEMENT_LOCATORS = Map.of(
        "submit", By.cssSelector("input[type='submit'][value='Login']")
    );

    public LoginForm(WebDriver driver) {
        super(driver);
    }

    @Override
    protected void initializeValidators() {
        validators.put("login", new LoginCredentialsValidator());
    }

    /**
     * Navigate to login page
     */
    public LoginForm navigateTo() {
        driver.get(URL);
        return this;
    }

    /**
     * Login with credentials
     */
    public LoginForm login(String email, String password) {
        fillField("email", email);
        fillField("password", password);
        return this;
    }

    /**
     * Check if login was successful
     */
    public boolean isLoginSuccessful() {
        try {
            // After successful login, user is redirected to "My Account" page
            var accountElement = waitForElement(By.cssSelector("div#content h2"));
            return accountElement.getText().equals("My Account");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Alternative check for successful login
     */
    public boolean isAccountPageDisplayed() {
        return driver.getCurrentUrl().contains("route=account/account");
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
        throw new UnsupportedOperationException("Login form does not have radio buttons");
    }

    @Override
    protected By getSubmitButtonLocator() {
        return By.cssSelector("input[type='submit'][value='Login']");
    }

    @Override
    protected By getErrorLocator(String fieldName) {
        // Login form doesn't have individual field errors, only general error
        throw new UnsupportedOperationException("Login form uses general error messages");
    }

    @Override
    protected By getGeneralErrorLocator() {
        return By.cssSelector("div.alert.alert-danger");
    }
}
