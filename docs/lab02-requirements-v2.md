# Railway Ticketing Portal — Software Requirements v2

Version 2 of the requirements from [Lab 1](lab01-requirements.md), rewritten to pass the
requirements quality checklist of Lab 2. The review that led to these changes is in
[lab02-requirements-review.md](lab02-requirements-review.md).

This is the **current baseline** for the following labs.

## 1. Conventions

**Requirement pattern.** Requirements use the EARS patterns, in active voice:

- Ubiquitous: *The system shall &lt;response&gt;.*
- Event-driven: *When &lt;trigger&gt;, the system shall &lt;response&gt;.*
- State-driven: *While &lt;state&gt;, the system shall &lt;response&gt;.*
- Unwanted behaviour (exception): *If &lt;condition&gt;, then the system shall &lt;response&gt;.*

**Columns.**

- **Pri** is the implementation priority: H (high), M (medium), L (low). At most 60 % of the requirements are H.
- **Value** is the business value: H, M or L.
- **Source** gives where the requirement comes from. P1–P7 are paragraphs of the problem statement (section 2). Named sources are stakeholders or regulations.

**Glossary.**

| Term | Meaning |
|------|---------|
| Base fare | Distance-based price of one ticket, in EUR, with no discounts. |
| Ticket price | Price of one ticket after all discounts applied so far. |
| Departure time | Scheduled departure of the train from the origin station, local time, minute precision. |
| Child | Passenger younger than 16 years on the travel date. |
| Booking | One paid set of tickets created from one shopping cart. |
| Reservation | One ticket inside a booking, linked to a specific train and date. |
| Booking channel | Web portal, mobile app, ticket office or call centre. |

## 2. Problem statement (traceability sources)

| ID | Paragraph of the Lab 1 problem statement |
|----|------------------------------------------|
| P1 | Distance-based pricing; basic and advanced search; one-way, round trip and multi-city. |
| P2 | Dynamic pricing rules (rush hour, saver, rail cards, child); shopping cart kept for one week. |
| P3 | Previous reservations across booking channels; create, modify and cancel. |
| P4 | Customer profile management: add, edit, view. |
| P5 | Passenger types, concessions, promotions and coupons. |
| P6 | Multi-language UI: Spanish, German, French, English; requests for more languages. |
| P7 | Automated supplier payments, reconciliation, adjustments; SAP, QuickBooks, Microsoft AX. |

## 3. Functional requirements

### 3.1 Train search

| ID | Requirement | Pri | Value | Source | Rationale |
|----|-------------|-----|-------|--------|-----------|
| FR-1.1 | When the user submits origin station, destination station and travel date, the system shall display the trains that match all three values. | H | H | P1 | Finding a train is the entry point to every sale. |
| FR-1.2 | The system shall offer the trip types one-way, round trip and multi-city on the search form. | H | H | P1 | The three trip types are named in the problem statement. |
| FR-1.3 | When the user selects round trip, the system shall require a return date equal to or later than the outbound date. | M | M | P1 | A return earlier than the outbound journey is impossible. |
| FR-1.4 | When the user selects multi-city, the system shall accept 2 to 6 legs, each starting at the destination station of the previous leg. | M | M | P1, Product owner | The limit of 6 legs keeps the search response within NFR-1. |
| FR-1.5 | The system shall let the user filter search results by departure time window. | M | M | P1 | Part of advanced search. |
| FR-1.6 | The system shall let the user filter search results by maximum number of changes. | M | M | P1 | Part of advanced search. |
| FR-1.7 | The system shall let the user filter search results by travel class (first or second). | L | L | P1 | Part of advanced search. |
| FR-1.8 | The system shall let the user filter search results by price range in EUR. | L | L | P1 | Part of advanced search. |
| FR-1.9 | For each train in the results, the system shall display departure time, arrival time, journey duration, number of changes and total price for the selected passengers. | H | H | P1 | The user compares trains by these values. |
| FR-1.10 | The system shall let the user sort search results by departure time, journey duration or price, in ascending or descending order. | L | M | P1 | Shortens the time to find the preferred train. |
| FR-1.11 | If the origin and destination stations are identical, then the system shall display "Origin and destination must be different". | M | L | P1 | Exception of FR-1.1. |
| FR-1.12 | If the travel date is earlier than the current date, then the system shall display "Travel date cannot be in the past". | M | L | P1 | Exception of FR-1.1. |
| FR-1.13 | If no train matches the search, then the system shall display "No trains found". | M | L | P1 | Exception of FR-1.1. |

### 3.2 Pricing

| ID | Requirement | Pri | Value | Source | Rationale |
|----|-------------|-----|-------|--------|-----------|
| FR-2.1 | The system shall calculate the base fare as the rail distance in km between origin and destination multiplied by the configured rate in EUR per km. | H | H | P1 | Distance-based pricing is stated in the problem statement. |
| FR-2.2 | The system shall charge the base fare for trains with a departure time from 00:00 to 09:29 or from 16:01 to 19:30. | H | H | P2 | Rush-hour rule. |
| FR-2.3 | The system shall apply a 5 % saver discount to the base fare for trains with a departure time from 09:30 to 16:00 or from 19:31 to 23:59. | H | H | P2 | Saver rule; boundaries follow FR-2.2. |
| FR-2.4 | When the passenger holds a valid "over 60s" rail card, the system shall apply a 34 % discount to the ticket price. | H | H | P2 | Over 60s rail card rule. |
| FR-2.5 | When the passenger holds a valid family rail card and the booking includes a child, the system shall apply a 50 % discount to the ticket price. | H | H | P2 | Family rail card rule. |
| FR-2.6 | When the booking includes a child and the passenger holds no family rail card, the system shall apply a 10 % discount to the ticket price. | H | M | P2 | Child discount without family card. |
| FR-2.7 | The system shall apply discounts in the order time, rail card, child, each to the ticket price, and round the final price half-up to 0.01 EUR. | H | H | P2, Product owner | Removes ambiguity about combined discounts (see FR-2.4 to FR-2.6). |
| FR-2.8 | The system shall store at most one rail card in a customer profile. | M | M | P2 | "You can only hold one type of rail card". |
| FR-2.9 | If the user adds a second rail card to a profile, then the system shall display "You can only hold one type of rail card" and keep the existing card. | M | L | P2 | Exception of FR-2.8. |
| FR-2.10 | When the user enters a valid coupon code during booking, the system shall deduct the coupon value from the cart total. | M | M | P5 | Coupons are applied during booking. |
| FR-2.11 | If the coupon code is unknown, expired or already used, then the system shall display which of the three applies and keep the cart total unchanged. | M | L | P5 | Exception of FR-2.10. |
| FR-2.12 | On the payment page, the system shall display the base fare, each applied discount in EUR and the final price of every ticket. | M | M | Customer service | Explains the price and reduces complaints. |

### 3.3 Shopping cart and booking

| ID | Requirement | Pri | Value | Source | Rationale |
|----|-------------|-----|-------|--------|-----------|
| FR-3.1 | The system shall let a logged-in user add up to 20 tickets to one shopping cart. | H | H | P2, Product owner | Tickets are collected in a cart for a single booking. |
| FR-3.2 | The system shall let the user remove any ticket from the shopping cart. | M | M | P2 | The user corrects the cart content. |
| FR-3.3 | When the user pays for the shopping cart, the system shall create one booking that contains all tickets in the cart. | H | H | P2, P3 | "Tickets can be added to a shopping cart in a single booking". |
| FR-3.4 | The system shall keep a shopping cart available to its owner for 168 hours from the cart creation time. | H | M | P2 | "Users have access for a whole week". |
| FR-3.5 | When 168 hours have passed since cart creation, the system shall empty the cart. | M | M | P2 | Ends the retention period of FR-3.4. |
| FR-3.6 | When the cart content changes, the system shall recalculate the cart total within 1 second. | M | M | P2 | The user sees the correct total at all times. |
| FR-3.7 | When the user confirms payment, the system shall check that every train in the cart has a free seat for each ticket. | H | H | Operations | Prevents overbooking. |
| FR-3.8 | If a train in the cart has no free seat at payment confirmation, then the system shall stop the payment, name the train and keep the cart unchanged. | H | M | Operations | Exception of FR-3.7. |
| FR-3.9 | If the payment provider declines the payment, then the system shall display the decline reason and keep the cart unchanged. | H | M | Payment provider | Exception of FR-3.3. |
| FR-3.10 | When the payment succeeds, the system shall send a confirmation e-mail with a unique booking reference within 5 minutes. | M | M | Customer service | The customer needs proof of purchase. |

### 3.4 Reservation management

| ID | Requirement | Pri | Value | Source | Rationale |
|----|-------------|-----|-------|--------|-----------|
| FR-4.1 | The system shall display to the user all reservations linked to the user's account from every booking channel. | M | H | P3 | "See previous reservations across various booking channels". |
| FR-4.2 | While the train of a reservation has a departure time later than the current time, the system shall let the user change its travel date, departure time or passengers. | M | M | P3 | "Modify" in the problem statement. |
| FR-4.3 | When the user changes a reservation, the system shall recalculate its price with FR-2.1 to FR-2.7 and charge or refund the difference. | M | M | P3 | A changed journey has a different price. |
| FR-4.4 | While the train of a reservation has a departure time later than the current time, the system shall let the user cancel the reservation. | H | M | P3 | "Cancel" in the problem statement. |
| FR-4.5 | When the user cancels a reservation, the system shall release its seat within 1 minute. | M | M | Operations | Other customers can buy the seat. |
| FR-4.6 | When the user cancels a reservation, the system shall refund the amount defined by the refund policy to the original payment method within 14 days. | M | H | Legal | Consumer protection law. |
| FR-4.7 | If the train of a reservation has departed, then the system shall hide the change and cancel actions of that reservation. | M | L | P3 | Exception of FR-4.2 and FR-4.4. |

### 3.5 Customer profile management

| ID | Requirement | Pri | Value | Source | Rationale |
|----|-------------|-----|-------|--------|-----------|
| FR-5.1 | The system shall let a visitor register a customer profile with name, e-mail, phone number, date of birth and preferred language. | H | H | P4 | "Add consumer profiles". |
| FR-5.2 | The system shall let a logged-in user edit every field of the user's own customer profile. | M | M | P4 | "Edit consumer profiles". |
| FR-5.3 | The system shall let a logged-in user view the user's own customer profile. | M | M | P4 | "View consumer profiles". |
| FR-5.4 | If the e-mail address is already registered, then the system shall display "E-mail already registered" and keep the existing profile unchanged. | M | L | P4 | Exception of FR-5.1; e-mail identifies the customer. |
| FR-5.5 | If the date of birth is later than the current date, then the system shall reject the profile and display "Invalid date of birth". | L | L | P4 | Exception of FR-5.1. |
| FR-5.6 | If a user younger than 60 years adds an "over 60s" rail card, then the system shall reject the card and display "Over 60s rail card requires age 60 or older". | M | M | P2, P4 | Prevents unjustified discounts (FR-2.4). |

### 3.6 Passenger types and promotions

| ID | Requirement | Pri | Value | Source | Rationale |
|----|-------------|-----|-------|--------|-----------|
| FR-6.1 | The system shall offer the passenger types adult, child and senior (60 years or older) for every ticket. | H | M | P5 | Passenger types determine the concessions. |
| FR-6.2 | The system shall let an administrator create a promotion with name, discount percentage, validity period and maximum number of uses. | M | M | P5, Marketing | Marketing runs time-limited campaigns. |
| FR-6.3 | The system shall let an administrator deactivate a promotion. | L | L | P5, Marketing | Stops a campaign early. |
| FR-6.4 | When the validity period of a promotion ends, the system shall stop applying the promotion to new bookings. | M | M | P5 | Expired promotions give no discount. |

### 3.7 Multi-language support

| ID | Requirement | Pri | Value | Source | Rationale |
|----|-------------|-----|-------|--------|-----------|
| FR-7.1 | The system shall display the user interface in the language the user selects from English, Spanish, German and French. | H | H | P6 | The four languages are named in the problem statement. |
| FR-7.2 | When the user selects a language, the system shall store it in the customer profile. | L | L | P6 | The choice persists between sessions. |
| FR-7.3 | The system shall send e-mails and tickets in the language stored in the customer profile. | M | M | P6 | Consistent language in all communication. |
| FR-7.4 | The system shall let the user send a request for an additional language through a request form. | L | L | P6 | "Additional languages can be requested". |
| FR-7.5 | If a text has no translation in the selected language, then the system shall display the English text. | L | L | Product owner | No screen shows an empty text. |

### 3.8 Supplier payments and accounting integration

| ID | Requirement | Pri | Value | Source | Rationale |
|----|-------------|-----|-------|--------|-----------|
| FR-8.1 | On the payment date configured for each supplier, the system shall pay the supplier the amount due. | H | H | P7, Finance | Automated supplier payments. |
| FR-8.2 | Every day at 02:00, the system shall match each payment with its bookings and produce a reconciliation report listing unmatched items. | M | H | P7, Finance | Automated reconciliation. |
| FR-8.3 | The system shall let a user with the finance role record an adjustment with amount, reason and reference to the original payment. | M | M | P7, Finance | Manual adjustments. |
| FR-8.4 | The system shall export bookings, payments and adjustments to SAP, Intuit QuickBooks and Microsoft AX. | M | H | P7, Finance | Named external accounting systems. |
| FR-8.5 | If an export to an accounting system fails, then the system shall retry it 3 times at 15-minute intervals and e-mail the finance team when the third retry fails. | M | M | Finance | Exception of FR-8.4. |

## 4. Non-functional requirements

| ID | Requirement | Pri | Value | Source | Rationale |
|----|-------------|-----|-------|--------|-----------|
| NFR-1 | The system shall return search results within 2 seconds for 95 % of searches at a load of 1,000 searches per minute. | H | H | Product owner | Slow search drives customers away. |
| NFR-2 | The system shall calculate the price of one ticket within 200 ms. | M | M | Product owner | Price calculation is part of every search result (NFR-1). |
| NFR-3 | The system shall serve 10,000 concurrent logged-in users within the response time of NFR-1. | M | H | Operations | Expected peak load during holidays. |
| NFR-4 | The system shall serve user requests during 99.9 % of each calendar month, excluding announced maintenance windows of up to 4 hours per month. | H | H | Operations | Downtime means lost sales. |
| NFR-5 | If booking creation fails for a captured payment, then the system shall refund the payment within 1 hour. | H | H | Finance, Legal | The customer never pays without a booking. |
| NFR-6 | The system shall encrypt all traffic between clients and servers with TLS 1.2 or higher. | H | H | Security officer | Protects personal and payment data. |
| NFR-7 | The system shall store passwords only as salted one-way hashes. | H | H | Security officer | Leaked data reveals no passwords. |
| NFR-8 | The system shall process card payments through a PCI DSS Level 1 certified payment provider and store no full card numbers. | H | H | PCI DSS | Card data rules; the negative is justified for security. |
| NFR-9 | The system shall show each user only the profiles and reservations that belong to that user. | H | H | Security officer, GDPR | Personal data protection. |
| NFR-10 | The system shall give access to supplier payment and adjustment functions only to users with the finance role. | H | H | Finance, Security officer | Prevents fraud. |
| NFR-11 | When a user requests a data export, the system shall provide all personal data of that user in a machine-readable file within 30 days. | M | M | GDPR Art. 20 | Right to data portability. |
| NFR-12 | When a user requests deletion, the system shall delete the personal data of that user within 30 days, except the records retained by NFR-21. | M | M | GDPR Art. 17 | Right to erasure. |
| NFR-13 | The system shall calculate all prices with decimal arithmetic exact to 0.01 EUR. | H | H | Finance | Rounding errors cause reconciliation mismatches (FR-8.2). |
| NFR-14 | The system shall let a logged-in user book a one-way ticket in at most 5 screens. | M | H | Product owner | Short booking flow increases conversion. |
| NFR-15 | The web UI shall meet all WCAG 2.1 level AA success criteria. | M | M | EU Accessibility Act | Legal requirement for public transport services. |
| NFR-16 | The web UI shall pass the end-to-end test suite on the two most recent major versions of Chrome, Firefox, Safari and Edge on the release date. | M | M | Product owner | Covers the browsers of most customers. |
| NFR-17 | The web UI shall display all content without horizontal scrolling on screens 360 px wide or wider. | L | M | Product owner | Many customers book on phones. |
| NFR-18 | The system shall format dates, times and currency amounts according to the conventions of the selected language. | L | L | P6 | Localization of displayed data. |
| NFR-19 | The system shall let an administrator change discount percentages and time windows of pricing rules without a new software release. | M | H | P2, Product owner | Pricing rules are dynamic. |
| NFR-20 | Automated unit tests shall cover at least 90 % of the statements of the pricing module. | M | M | QA lead | Pricing errors directly cost money. |
| NFR-21 | The system shall log every payment, adjustment and reservation change with user ID and timestamp and keep the log for 7 years. | H | H | Finance, Tax law | Audit and tax obligations. |
| NFR-22 | The system shall restore service within 4 hours of a failure, losing at most the data of the last 1 hour. | M | H | Operations | Limits the impact of outages. |

## Appendix A. Candidates for a future phase

Not part of the current scope (checklist item BR7):

- Translation of the UI into languages requested through FR-7.4.
- Seat selection on a coach map.
- Loyalty points for frequent travellers.
