# language: en
Feature: User registration and retrieval
  The API enforces the README business rules for users in a room.

  Scenario: Register an admin and retrieve it from room 1
    Given the DNI service accepts the DNI
    When I register a user named "pablo" with role "admin" and valid details
    Then the API responds with status 201 and a user id
    When I retrieve the newly registered user
    Then the API responds with status 200 and returns that user's data

  Scenario: Register a superadmin and send an SMS notification
    Given the DNI service accepts the DNI
    When I register a user named "lucia" with role "superadmin" and valid details
    Then the API responds with status 201 and a user id
    And the superadmin notification is sent with message "usuario guardado"

  Scenario Outline: Reject invalid business data
    Given the DNI service accepts the DNI
    When I register a user with invalid "<field>" data
    Then the API responds with status 409 and validation error "<message>"

    Examples:
      | field | message                  |
      | name  | error validation userName |
      | email | error validation email   |
      | role  | error validation rol     |
      | dni   | error validation dni     |

  Scenario: Reject a duplicate email ignoring case
    Given the DNI service accepts the DNI
    When I register a user named "pablo" with role "admin" and valid details
    Then the API responds with status 201 and a user id
    When I register a second user using the same email with different case
    Then the API responds with status 409 and validation error "error validation email"
