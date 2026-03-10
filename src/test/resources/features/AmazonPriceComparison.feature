@amazon @priceComparison
Feature: Amazon Product Price Comparison

  As an online shopper
  I want to sort search results by price and compare available products
  So that I can verify the cheapest available product appears first

  Background:
    Given I launch the Amazon website
    And I handle any popups or login dialogs that appear

  @smoke @priceSort
  Scenario: Verify first available product is cheaper than second after sorting Low to High
    When I search for "headphones"
    And I apply the sorting option "Price: Low to High"
    Then I should be able to identify the first two available products for purchase
    And I verify that the price of the first available product is less than or equal to the second available product

  @regression @unavailableSkip
  Scenario: Skip unavailable products and compare prices of available ones
    When I search for "bluetooth speaker"
    And I apply the sorting option "Price: Low to High"
    Then I should be able to identify the first two available products for purchase
    And I verify that the price of the first available product is less than or equal to the second available product

  @regression @priceMultiProduct
  Scenario Outline: Price comparison for multiple product categories sorted Low to High
    When I search for "<product>"
    And I apply the sorting option "Price: Low to High"
    Then I should be able to identify the first two available products for purchase
    And I verify that the price of the first available product is less than or equal to the second available product

    Examples:
      | product        |
      | headphones     |
      | laptop         |
      | wireless mouse |