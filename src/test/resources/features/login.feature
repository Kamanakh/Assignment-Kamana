Feature: User Login
  As a registered user
  I want to log in to my account
  So that I can access my account features

  Background:
    Given I am on the login page

  @positive @login
  Scenario: Successful login with valid credentials
    When I login with valid credentials
      | email    | test@example.com |
      | password | ValidPass123     |
    Then I should be logged in successfully

  @negative @login
  Scenario: Login fails with invalid email
    When I login with invalid credentials
      | scenario | invalid_email |
    Then I should see the invalid credentials error message

  @negative @login
  Scenario: Login fails with invalid password
    When I login with invalid credentials
      | scenario | invalid_password |
    Then I should see the invalid credentials error message

  @negative @login
  Scenario: Login fails with both invalid credentials
    When I login with invalid credentials
      | scenario | both_invalid |
    Then I should see the invalid credentials error message

  @negative @login
  Scenario: Login fails with empty email
    When I login with invalid credentials
      | scenario | empty_email |
    Then I should see the invalid credentials error message

  @negative @login
  Scenario: Login fails with empty password
    When I login with invalid credentials
      | scenario | empty_password |
    Then I should see the invalid credentials error message
