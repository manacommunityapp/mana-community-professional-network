Feature: Community Professional Network (CPN) health and authentication boundary verification

  Background:
    * url baseUrl

  Scenario: Actuator health responds and unauthenticated CPN API endpoints are denied
    Given path '/actuator/health'
    When method GET
    Then status 200

    Given path '/api/v1/cpn/analytics/user/00000000-0000-0000-0000-000000000001'
    When method GET
    Then match [401, 403] contains responseStatus
