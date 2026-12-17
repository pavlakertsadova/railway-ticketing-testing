Feature: Ticket pricing with time-based and rail card discounts
  As a passenger
  I want the ticket price to include all discounts I am entitled to
  So that I pay the correct fare for my journey

  Background:
    Given the base fare for the journey from "Sofia" to "Plovdiv" is 100.00

  Scenario Outline: Time of departure decides between full fare and saver ticket
    Given I have no rail card
    And I am traveling without a child
    When I buy a ticket for a train departing at <departure>
    Then the ticket type is "<ticket type>"
    And the ticket price is <price>

    Examples:
      | departure | ticket type | price  |
      | 06:00     | full fare   | 100.00 |
      | 09:29     | full fare   | 100.00 |
      | 09:30     | saver       | 95.00  |
      | 12:00     | saver       | 95.00  |
      | 16:00     | saver       | 95.00  |
      | 16:01     | full fare   | 100.00 |
      | 19:30     | full fare   | 100.00 |
      | 19:31     | saver       | 95.00  |
      | 23:00     | saver       | 95.00  |

  Scenario Outline: Rail card and child discounts are added to the time-based price
    Given I hold <rail card> rail card
    And I am traveling <child>
    When I buy a ticket for a train departing at <departure>
    Then the ticket price is <price>

    Examples:
      | rail card     | child             | departure | price  |
      | an "over 60s" | without a child   | 08:00     | 66.00  |
      | an "over 60s" | without a child   | 10:00     | 62.70  |
      | a "family"    | with a child      | 08:00     | 50.00  |
      | a "family"    | with a child      | 10:00     | 47.50  |
      | a "family"    | without a child   | 08:00     | 100.00 |
      | no            | with a child      | 08:00     | 90.00  |
      | no            | with a child      | 10:00     | 85.50  |
      | an "over 60s" | with a child      | 08:00     | 59.40  |

  Scenario: A customer cannot hold two rail cards
    Given I hold an "over 60s" rail card
    When I try to add a "family" rail card to my profile
    Then I see the error "You can only hold one type of rail card"
    And my profile still has only the "over 60s" rail card
