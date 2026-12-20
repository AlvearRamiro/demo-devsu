Feature: The API rejects what the business does not allow

  Background:
    * url baseUrl
    * def customer = call read('classpath:karate/common/create-customer.feature') { name: 'Luis Paz' }
    * def customerId = customer.customerId
    Given path '/api/v1/accounts'
    And request { customerId: '#(customerId)', accountNumber: '#(digits(10))', type: 'CHECKING', initialBalance: 100 }
    When method post
    Then status 201
    * def accountId = response.accountId

  Scenario: A withdrawal larger than the balance is rejected and changes nothing
    Given path '/api/v1/movements'
    And request { accountId: '#(accountId)', amount: -100.01 }
    When method post
    Then status 409
    And match response contains { code: 'INSUFFICIENT_BALANCE', detail: 'Insufficient balance' }

    Given path '/api/v1/accounts', accountId
    When method get
    Then match response.balance == 100

  Scenario: An inactive account accepts no movements
    Given path '/api/v1/accounts', accountId
    And request { type: 'CHECKING', status: 'INACTIVE' }
    When method put
    Then status 200

    Given path '/api/v1/movements'
    And request { accountId: '#(accountId)', amount: 50 }
    When method post
    Then status 409
    And match response.code == 'ACCOUNT_INACTIVE'

  Scenario: An account cannot be opened for a customer that does not exist
    Given path '/api/v1/accounts'
    And request { customerId: '#(java.util.UUID.randomUUID() + "")', accountNumber: '#(digits(10))', type: 'SAVINGS', initialBalance: 10 }
    When method post
    Then status 404
    And match response.code == 'CUSTOMER_NOT_FOUND'

  Scenario Outline: The report rejects <case>
    Given path '/api/v1/reports'
    And params <params>
    When method get
    Then status <status>
    And match response.code == '<code>'

    Examples:
      | case                     | params                                                                     | status | code              |
      | an unknown customer      | { customerId: '00000000-0000-0000-0000-000000000000', from: '2026-01-01', to: '2026-01-31' } | 404    | CUSTOMER_NOT_FOUND |
      | a period ending too soon | { customerId: '#(customerId)', from: '2026-02-01', to: '2026-01-31' }      | 400    | VALIDATION_FAILED |
      | a placeholder for the id | { customerId: '<the customerId>', from: '2026-01-01', to: '2026-01-31' }   | 400    | VALIDATION_FAILED |
