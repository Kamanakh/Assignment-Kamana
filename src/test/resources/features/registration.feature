Feature: Account Registration
  As a new user
  I want to register an account
  So that I can access the Tutorial Ninja platform

  @positive @registration
  Scenario: Successful account registration with valid data
    Given I am on the registration page
    When I fill in the registration form with valid data
      | firstName | John              |
      | lastName  | Doe               |
      | email     | john.doe@test.com |
      | telephone | 1234567890        |
      | password  | SecurePass123     |
    And I agree to the privacy policy
    And I submit the registration form
    Then I should see the account created confirmation page

  @negative @registration @validation
  Scenario: Validate all registration form fields with invalid data
    Given I am on the registration page
    When I test all field validations with invalid data
    Then all field validation errors should be displayed correctly

  @negative @registration
  Scenario: Registration fails when privacy policy is not accepted
    Given I am on the registration page
    When I fill in the registration form with valid data
      | firstName | John              |
      | lastName  | Doe               |
      | email     | john.doe@test.com |
      | telephone | 1234567890        |
      | password  | SecurePass123     |
    And I do not agree to the privacy policy
    And I submit the registration form
    Then I should see the privacy policy error message
