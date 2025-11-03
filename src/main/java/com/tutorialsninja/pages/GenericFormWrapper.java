package com.tutorialsninja.pages;

import com.tutorialsninja.validators.FieldValidator;
import com.tutorialsninja.validators.ValidationResult;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


public abstract class GenericFormWrapper<F extends GenericFormWrapper<F>> {
    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final Map<String, FieldValidator> validators;

    protected GenericFormWrapper(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        this.validators = new HashMap<>();
        initializeValidators();
    }

    /**
     * Initialize field validators - to be implemented by subclasses
     */
    protected abstract void initializeValidators();

    /**
     * Returns the current instance cast to the specific form type
     */
    @SuppressWarnings("unchecked")
    protected F self() {
        return (F) this;
    }

    /**
     * Fill a form field with the given value
     */
    public F fillField(String fieldName, String value) {
        var element = wait.until(ExpectedConditions.presenceOfElementLocated(
            getFieldLocator(fieldName)
        ));
        element.clear();
        element.sendKeys(value);
        return self();
    }

    /**
     * Fill a form field with value and disable HTML5 validation for testing
     */
    public F fillFieldWithoutHtml5Validation(String fieldName, String value) {
        var element = wait.until(ExpectedConditions.presenceOfElementLocated(
            getFieldLocator(fieldName)
        ));

        var jsExecutor = (org.openqa.selenium.JavascriptExecutor) driver;

        // Disable HTML5 validation by removing type attribute if it's email
        try {
            String currentType = element.getAttribute("type");
            if ("email".equals(currentType)) {
                jsExecutor.executeScript("arguments[0].setAttribute('type', 'text');", element);
            }
        } catch (Exception e) {
            // Ignore if type attribute manipulation fails
        }

        // Remove maxlength attribute to allow testing with longer values
        try {
            jsExecutor.executeScript("arguments[0].removeAttribute('maxlength');", element);
        } catch (Exception e) {
            // Ignore if maxlength removal fails
        }

        element.clear();

        // Use JavaScript to set value directly to bypass any client-side validation
        jsExecutor.executeScript("arguments[0].value = arguments[1];", element, value);

        return self();
    }

    /**
     * Click an element (button, checkbox, radio button)
     */
    public F clickElement(String elementName) {
        var element = wait.until(ExpectedConditions.elementToBeClickable(
            getElementLocator(elementName)
        ));
        element.click();
        return self();
    }

    /**
     * Select a radio button option
     */
    public F selectRadioOption(String radioGroupName, String option) {
        var element = wait.until(ExpectedConditions.elementToBeClickable(
            getRadioLocator(radioGroupName, option)
        ));
        element.click();
        return self();
    }

    /**
     * Submit the form
     */
    public void submit() {
        var submitButton = wait.until(ExpectedConditions.elementToBeClickable(
            getSubmitButtonLocator()
        ));
        submitButton.click();
    }

    /**
     * Validate a field with invalid data and return the error message
     */
    public ValidationResult validateField(String fieldName, String invalidValue) {
        var validator = validators.get(fieldName);
        if (validator == null) {
            throw new IllegalArgumentException("No validator found for field: " + fieldName);
        }
        return validator.validate(this.self(), invalidValue);
    }

    /**
     * Get validation error message for a specific field
     */
    public Optional<String> getFieldError(String fieldName) {
        try {
            // Wait for error element to appear (with short timeout)
            var shortWait = new WebDriverWait(driver, Duration.ofSeconds(2));
            var errorElement = shortWait.until(
                ExpectedConditions.presenceOfElementLocated(getErrorLocator(fieldName))
            );
            return errorElement.isDisplayed()
                ? Optional.of(errorElement.getText().trim())
                : Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /**
     * Get general error message (for entire form)
     */
    public Optional<String> getGeneralError() {
        try {
            var errorElement = driver.findElement(getGeneralErrorLocator());
            return errorElement.isDisplayed()
                ? Optional.of(errorElement.getText().trim())
                : Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /**
     * Check if element is displayed
     */
    public boolean isElementDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Wait for an element to be visible
     */
    public WebElement waitForElement(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    // Abstract methods to be implemented by specific form classes

    protected abstract By getFieldLocator(String fieldName);

    protected abstract By getElementLocator(String elementName);

    protected abstract By getRadioLocator(String radioGroupName, String option);

    protected abstract By getSubmitButtonLocator();

    protected abstract By getErrorLocator(String fieldName);

    protected abstract By getGeneralErrorLocator();
}
