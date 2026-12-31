Feature: Unified Services Platform domains and facility tickets API verification

  Background:
    * url baseUrl

  Scenario: Unauthenticated calls fail and authenticated resident lists service domains & tickets
    * configure headers = null
    Given path '/api/v1/services-platform/domains'
    When method GET
    Then match [401, 403] contains responseStatus

    Given path '/api/v1/services-platform/domains'
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then status 200

    Given path '/api/v1/services-platform/community/facility-tickets'
    And param communityId = communityId
    And header Authorization = 'Bearer ' + adminToken
    When method GET
    Then match [200, 403] contains responseStatus
