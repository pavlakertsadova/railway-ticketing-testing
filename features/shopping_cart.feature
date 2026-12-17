Feature: Shopping cart and single booking
  As a logged-in customer
  I want to collect several tickets in a shopping cart
  So that I can pay for all of them in a single booking

  Background:
    Given I am logged in as "maria@example.com"
    And my shopping cart is empty

  Scenario: Add several tickets to the cart
    When I add a ticket "Sofia - Plovdiv" priced 95.00 to the cart
    And I add a ticket "Plovdiv - Burgas" priced 60.00 to the cart
    Then the cart contains 2 tickets
    And the cart total is 155.00

  Scenario: Remove a ticket from the cart
    Given my cart contains the tickets:
      | ticket           | price |
      | Sofia - Plovdiv  | 95.00 |
      | Plovdiv - Burgas | 60.00 |
    When I remove the ticket "Plovdiv - Burgas"
    Then the cart contains 1 ticket
    And the cart total is 95.00

  Scenario: Pay for all tickets in a single booking
    Given my cart contains the tickets:
      | ticket           | price |
      | Sofia - Plovdiv  | 95.00 |
      | Plovdiv - Burgas | 60.00 |
    When I pay 155.00 with a valid card
    Then one booking with 2 tickets is created
    And I receive a confirmation e-mail with the booking reference
    And my shopping cart is empty

  Scenario Outline: The cart is available for one week
    Given I created a cart with 1 ticket on "2026-11-01 10:00"
    When I open my cart on "<opened at>"
    Then the cart is "<status>"

    Examples:
      | opened at        | status    |
      | 2026-11-07 10:00 | available |
      | 2026-11-08 09:59 | available |
      | 2026-11-08 10:00 | expired   |
      | 2026-11-09 10:00 | expired   |

  Scenario: Seat is no longer available at checkout
    Given my cart contains a ticket for train "IC101" on "2026-11-10"
    And train "IC101" on "2026-11-10" becomes fully booked
    When I try to pay for my cart
    Then I see the error "Train IC101 is fully booked"
    And no booking is created
    And I am not charged
