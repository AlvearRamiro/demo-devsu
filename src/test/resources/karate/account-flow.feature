Feature: A customer opens an account, moves money and gets the report

  Background:
    * url baseUrl
    * def customer = call read('classpath:karate/common/create-customer.feature') { name: 'Ana Torres' }
    * def customerId = customer.customerId
    * def accountNumber = digits(10)

  Scenario: The whole flow, from the customer to the detailed report
    Given path '/api/v1/accounts'
    And request { customerId: '#(customerId)', accountNumber: '#(accountNumber)', type: 'SAVINGS', initialBalance: 2000 }
    When method post
    Then status 201
    And match response contains { accountNumber: '#(accountNumber)', type: 'SAVINGS', status: 'ACTIVE', balance: 2000 }
    And match responseHeaders['Location'][0] == '/api/v1/accounts/' + response.accountId
    * def accountId = response.accountId

    Given path '/api/v1/movements'
    And request { accountId: '#(accountId)', amount: 600 }
    When method post
    Then status 201
    And match response contains { type: 'DEPOSIT', amount: 600, balance: 2600 }

    Given path '/api/v1/movements'
    And request { accountId: '#(accountId)', amount: -575 }
    When method post
    Then status 201
    And match response contains { type: 'WITHDRAWAL', amount: -575, balance: 2025 }

    Given path '/api/v1/accounts', accountId
    When method get
    Then status 200
    And match response contains { initialBalance: 2000, balance: 2025 }

    Given path '/api/v1/movements'
    And param accountId = accountId
    When method get
    Then status 200
    And match response.totalItems == 2
    And match response.items[*].amount == [-575, 600]

    Given path '/api/v1/reports'
    And params { customerId: '#(customerId)', from: '#(today)', to: '#(today)' }
    When method get
    Then status 200
    And match response contains { customerName: 'Ana Torres', from: '#(today)', to: '#(today)', detailed: false }
    And match response.accounts == '#[1]'
    And match response.accounts[0] contains { accountId: '#(accountId)', accountNumber: '#(accountNumber)', initialBalance: 2000, balance: 2025 }
    And match response.accounts[0].movements == '#notpresent'

    Given path '/api/v1/reports'
    And params { customerId: '#(customerId)', from: '#(today)', to: '#(today)', detailed: true }
    When method get
    Then status 200
    And match response.detailed == true
    And match response.accounts[0].movements == '#[2]'
    And match response.accounts[0].movements[*].amount == [600, -575]
    And match response.accounts[0].movements[*].balance == [2600, 2025]
    And match each response.accounts[0].movements contains { movementId: '#uuid', date: '#string' }

  Scenario: A customer who opened no accounts in the period gets an empty report
    Given path '/api/v1/reports'
    And params { customerId: '#(customerId)', from: '2025-01-01', to: '2025-01-31', detailed: true }
    When method get
    Then status 200
    And match response == { customerId: '#(customerId)', customerName: 'Ana Torres', from: '2025-01-01', to: '2025-01-31', detailed: true, accounts: [] }
