@smoke @ui
Feature: Shopping cart
  The customer can add products and see the cart update.

  Scenario Outline: Add a product to the cart
    Given the demo shop is open
    When the customer adds "<product>" to the cart
    Then the cart count is 1
    And the cart contains "<product>"

    Examples:
      | product  |
      | Notebook |
      | Pencil   |

  Scenario: Add products loaded from an Excel workbook
    Given the demo shop is open
    When the customer adds each product listed in the sample workbook
    Then the cart count is 2
    And the cart lists every product from the workbook
