@java-streams
Feature: Stream processing of scenario data
  The sample scores can be filtered, sorted, counted, and totaled without opening a browser.

  Scenario: Summarize passing scores from a data table
    Given the score rows are:
      | name  | score |
      | Ava   | 82    |
      | Ben   | 54    |
      | Cara  | 91    |
      | Dev   | 67    |
    When scores below 60 are removed and the rest are sorted
    Then the remaining scores are "67,82,91"
    And the total of the remaining scores is 240
    And the number of remaining scores is 3
