Feature: Train search
  As a passenger
  I want to search for trains by route, date and trip type
  So that I can find a train that fits my plans

  Background:
    Given today is "2026-11-02"
    And the following trains exist:
      | train | from    | to      | date       | departure | arrival | changes |
      | IC101 | Sofia   | Plovdiv | 2026-11-10 | 08:00     | 10:30   | 0       |
      | R205  | Sofia   | Plovdiv | 2026-11-10 | 14:15     | 17:20   | 1       |
      | IC102 | Plovdiv | Sofia   | 2026-11-12 | 18:00     | 20:30   | 0       |
      | IC310 | Plovdiv | Burgas  | 2026-11-11 | 09:45     | 13:00   | 0       |

  Scenario: Basic one-way search
    Given I select a "one-way" trip
    When I search for trains from "Sofia" to "Plovdiv" on "2026-11-10"
    Then I see 2 trains
    And the results include "IC101" and "R205"

  Scenario: Round trip search shows outbound and return trains
    Given I select a "round trip" trip
    When I search for trains from "Sofia" to "Plovdiv" on "2026-11-10" returning on "2026-11-12"
    Then the outbound results include "IC101" and "R205"
    And the return results include "IC102"

  Scenario: Multi-city search returns trains for every leg
    Given I select a "multi-city" trip
    When I search for the legs:
      | from    | to      | date       |
      | Sofia   | Plovdiv | 2026-11-10 |
      | Plovdiv | Burgas  | 2026-11-11 |
    Then the results for leg 1 include "IC101" and "R205"
    And the results for leg 2 include "IC310"

  Scenario: Advanced search filters by number of changes
    Given I select a "one-way" trip
    And I set the advanced filter "maximum changes" to 0
    When I search for trains from "Sofia" to "Plovdiv" on "2026-11-10"
    Then I see 1 train
    And the results include "IC101"

  Scenario Outline: Invalid search is rejected
    Given I select a "<trip type>" trip
    When I search for trains from "<from>" to "<to>" on "<date>" returning on "<return>"
    Then I see the error "<error>"

    Examples:
      | trip type  | from  | to      | date       | return     | error                                         |
      | one-way    | Sofia | Sofia   | 2026-11-10 |            | Origin and destination must be different      |
      | one-way    | Sofia | Plovdiv | 2026-11-01 |            | Travel date cannot be in the past             |
      | round trip | Sofia | Plovdiv | 2026-11-10 | 2026-11-09 | Return date cannot be before the outbound date |

  Scenario: No trains found
    Given I select a "one-way" trip
    When I search for trains from "Sofia" to "Varna" on "2026-11-10"
    Then I see the message "No trains found"
