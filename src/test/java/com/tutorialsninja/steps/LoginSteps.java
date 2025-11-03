package com.tutorialsninja.steps;

import com.tutorialsninja.pages.LoginForm;
import com.tutorialsninja.utils.DriverManager;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.datatable.DataTable;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class LoginSteps {
    private LoginForm loginForm;
    private Map<String, String> loginData;

    @Given("I am on the login page")
    public void iAmOnTheLoginPage() {
        loginForm = new LoginForm(DriverManager.getDriver());
        loginForm.navigateTo();
    }

    @When("I login with valid credentials")
    public void iLoginWithValidCredentials(DataTable dataTable) {
        loginData = dataTable.asMap(String.class, String.class);

        String email = loginData.get("email");
        String password = loginData.get("password");

        // First, create the account if it doesn't exist (register)
        // This ensures we have valid credentials to test with
        String uniqueEmail = email.replace("@", "+" + System.currentTimeMillis() + "@");

        try {
            var wait = new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(10));

            // Navigate to registration
            DriverManager.getDriver().get("https://tutorialsninja.com/demo/index.php?route=account/register");
            wait.until(ExpectedConditions.urlContains("route=account/register"));

            // Register the account
            var regForm = new com.tutorialsninja.pages.RegistrationForm(DriverManager.getDriver());
            regForm.registerWithValidData("Test", "User", uniqueEmail, "1234567890", password);
            regForm.submit();

            // Wait for registration success page
            wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("route=account/success"),
                ExpectedConditions.urlContains("route=account/account")
            ));

            // Navigate to logout first
            DriverManager.getDriver().get("https://tutorialsninja.com/demo/index.php?route=account/logout");
            wait.until(ExpectedConditions.urlContains("route=account/logout"));

            // Now go back to login page
            loginForm.navigateTo();
            wait.until(ExpectedConditions.urlContains("route=account/login"));

            // Login with the newly created account
            loginForm.login(uniqueEmail, password).submit();

        } catch (Exception e) {
            // If registration fails (maybe account exists), try logging in anyway
            loginForm.login(email, password).submit();
        }
    }

    @When("I login with invalid credentials")
    public void iLoginWithInvalidCredentials(DataTable dataTable) {
        loginData = dataTable.asMap(String.class, String.class);
        String scenario = loginData.get("scenario");

        // Use the validator to test invalid credentials
        var validationResult = loginForm.validateField("login", scenario);
    }

    @Then("I should be logged in successfully")
    public void iShouldBeLoggedInSuccessfully() {
        // Wait for redirect to account page
        var wait = new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlContains("route=account/account"),
            ExpectedConditions.urlContains("route=account/success")
        ));

        boolean isLoggedIn = loginForm.isAccountPageDisplayed() || loginForm.isLoginSuccessful();

        assertTrue(
            isLoggedIn,
            "User should be successfully logged in and redirected to account page"
        );
    }

    @Then("I should see the invalid credentials error message")
    public void iShouldSeeTheInvalidCredentialsErrorMessage() {
        var errorMessage = loginForm.getGeneralError();

        assertTrue(
            errorMessage.isPresent(),
            "Error message should be displayed for invalid credentials"
        );

        assertTrue(
            errorMessage.get().contains("No match for E-Mail Address and/or Password"),
            "Error message should indicate invalid credentials"
        );
    }
}
