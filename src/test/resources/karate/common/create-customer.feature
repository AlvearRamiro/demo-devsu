@ignore
Feature: Create a customer, called by the other features

  Scenario:
    Given url baseUrl
    And path '/api/v1/customers'
    And request
      """
      {
        "idNumber": "#(digits(10))",
        "name": "#(name)",
        "gender": "FEMALE",
        "age": 30,
        "address": "Main St 1",
        "phone": "+573119876543",
        "password": "change-me-please"
      }
      """
    When method post
    Then status 201
    * def customerId = response.customerId
