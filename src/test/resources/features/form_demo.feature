@ui @forms
Feature: Demo form interactions
  A visitor can enter text, choose a value, and submit the demo form.

  Scenario Outline: Submit a visitor profile
    Given the interaction demo page is open
    When the visitor submits this profile:
      | field   | value                    |
      | name    | <name>                   |
      | email   | <email>                  |
      | country | <country>                |
    Then the profile form shows a confirmation for "<name>" in "<country>"

    Examples:
      | name        | email                      | country |
      | Demo Reader | reader@example.invalid     | India   |
      | Sample User | sample@example.invalid     | Canada  |
