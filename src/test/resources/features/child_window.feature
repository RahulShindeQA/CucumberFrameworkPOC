@ui @browser
Feature: Child window handling
  The visitor can open a child window and return to the original page.

  Scenario: Open and close a child window
    Given the interaction demo page is open
    When the visitor scrolls down and opens the child window
    Then the child window shows "Child window is open"
    When the visitor closes the child window
    Then the original demo page is active
