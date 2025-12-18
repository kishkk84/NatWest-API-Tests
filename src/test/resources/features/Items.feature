@all
Feature: Manage Items using RESTful API

  This feature validates CRUD operations on the Objects API provided by restful api.

  Background:
    Given I have access to restful api system

  Scenario: Verify an item can be created
    And a "Apple MacBook Pro 16" item is created
    And is a "Intel Core i9" CPU model
    And has a price of "1849.99"
    When the request to add the item is made
    Then a 200 response code is returned
    And a "Apple MacBook Pro 16" is created

  Scenario Outline: Ability to return an item by Id
    And an item exists with name "<name>"
    When the request to get the item by id is made
    Then a <statusCode> response code is returned
    And the response should <expectation> "<name>"

    Examples:
      | name                 | statusCode | expectation |
      | Apple MacBook Pro 16 | 200        | contain     |
      | Non Existing Item    | 404        | not contain |

  Scenario Outline: Ability to list multiple items
    When I request the list of items using the parameter "<validInvalid>"
    Then I should receive a response with status code "<statusCode>"
    And the response should show "<result>"

    Examples:
      | validInvalid | statusCode | result            |
      | valid        | 200        | the list of items |
      | invalid      | 404        | Not Found         |

  Scenario Outline: Delete an existing item
    And an item exists with name "<name>"
    When the request to delete the item is made
    Then a <statusCode> response code is returned
    And the response should contain "<message>"

    Examples:
      | name         | message          | statusCode |
      | Test Kishore | has been deleted | 200        |
      | invalid      | doesn't exist    | 404        |

  Scenario Outline: Negative – Create item with invalid data
    And an item creation request with name "<name>", CPU "<cpu>", and price "<price>"
    When the request to add the item is made
    Then a 400 response code is returned
    And an error message should be returned

    Examples:
      | name | cpu           | price |
      | null | Intel Core i9 | 1800  |
      | Mac  | null          | 1800  |
      | Mac  | Intel Core i9 | abc   |