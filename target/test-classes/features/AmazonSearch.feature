@amazon @search
Feature: Amazon Product Search

  As an online shopper
  I want to search for products on Amazon
  So that I can find relevant products by keyword

  Background:
    Given I launch the Amazon website

  @smoke @searchBasic
  Scenario: Search for a single product by keyword
    When I handle any popups or login dialogs that appear
    And I search for "headphones"
    Then the search results page should display results for "headphones"

  @smoke @searchValidation
  Scenario: Search bar should accept input and return results
    When I handle any popups or login dialogs that appear
    And I search for "wireless mouse"
    Then the search results page should display results for "wireless mouse"

  @regression @multiSearch
  Scenario Outline: Search for multiple product categories
    When I handle any popups or login dialogs that appear
    And I search for "<product>"
    Then the search results page should display results for "<product>"

    Examples:
      | product        |
      | headphones     |
      | laptop         |
      | wireless mouse |
      | keyboard       |
      | webcam         |