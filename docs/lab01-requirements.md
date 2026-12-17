# Lab 1 — Railway Ticketing Portal: Software Requirements

## 1. Scope

The Railway Ticketing Portal is a web system for searching trains, pricing and booking tickets,
managing reservations and customer profiles, and handling supplier payments with external
accounting systems.

### 1.1 Assumptions about ambiguous rules

The lab text leaves some pricing rules open. These assumptions are used everywhere in this project
(features, code, tests):

| ID  | Assumption |
|-----|------------|
| A-1 | Time of travel is the train's **departure time** (local time of the departure station). |
| A-2 | Rush hour (full fare): departure **before 09:30**, or **after 16:00 up to and including 19:30**. |
| A-3 | Saver (5 % off): departure **from 09:30 up to and including 16:00**, or **after 19:30**. |
| A-4 | Discounts are cumulative and applied **multiplicatively** to the base fare: time discount first, then the rail card / child discount. |
| A-5 | "Traveling with a child" means at least one passenger in the booking is under 16 on the travel date. |
| A-6 | A "family" card holder **without** a child gets no card discount. An "over 60s" card holder traveling with a child gets 34 % (card) **and** 10 % (child without family card). |
| A-7 | Prices are rounded half-up to 2 decimal places only once, after all discounts. |

## 2. Functional requirements

### 2.1 Train search

| ID     | Requirement |
|--------|-------------|
| FR-1.1 | The user shall be able to search trains by origin station, destination station and travel date (**basic search**). |
| FR-1.2 | The user shall be able to choose the trip type: **one-way**, **round trip** or **multi-city**. |
| FR-1.3 | For a round trip, the system shall require a return date that is not earlier than the outbound date. |
| FR-1.4 | For a multi-city trip, the system shall accept 2 to N legs, where each leg starts at the previous leg's destination. |
| FR-1.5 | **Advanced search** shall allow filtering by departure time window, number of changes, train type, class and price range. |
| FR-1.6 | The search shall reject trips with the same origin and destination and trips with dates in the past. |
| FR-1.7 | Search results shall show departure/arrival time, duration, number of changes, and the price for the selected passengers. |
| FR-1.8 | Results shall be sortable by departure time, duration and price. |
| FR-1.9 | If no trains match, the system shall show a "no trains found" message. |

### 2.2 Pricing

| ID     | Requirement |
|--------|-------------|
| FR-2.1 | The base fare shall be calculated from the **distance** between origin and destination (distance-based pricing). |
| FR-2.2 | Trains departing in rush hour (A-2) shall be charged the **full fare**. |
| FR-2.3 | Trains departing in the saver window (A-3) shall get a **5 % saver discount**. |
| FR-2.4 | Holders of an **"over 60s" rail card** shall get a **34 % discount** on any ticket. |
| FR-2.5 | Holders of a **family rail card** traveling with a child under 16 shall get a **50 % discount** on any ticket. |
| FR-2.6 | Passengers traveling with a child under 16 **without** a family rail card shall get a **10 % discount**. |
| FR-2.7 | A customer shall hold **at most one** rail card; the system shall reject adding a second card. |
| FR-2.8 | The system shall apply passenger-type concessions, promotions and discount coupons during booking. |
| FR-2.9 | The system shall reject invalid, expired or already used coupons with a clear message. |
| FR-2.10 | The price breakdown (base fare, each discount, final price) shall be shown before payment. |

Pricing summary (per ticket, before coupons/promotions):

| Departure time         | Rail card | Child < 16 | Discounts applied | Price factor |
|------------------------|-----------|------------|-------------------|--------------|
| Rush hour              | none      | no         | —                 | 1.00         |
| Saver                  | none      | no         | 5 %               | 0.95         |
| Rush hour              | over 60s  | no         | 34 %              | 0.66         |
| Saver                  | over 60s  | no         | 5 %, 34 %         | 0.627        |
| Rush hour              | family    | yes        | 50 %              | 0.50         |
| Saver                  | family    | yes        | 5 %, 50 %         | 0.475        |
| Rush hour              | none      | yes        | 10 %              | 0.90         |
| Saver                  | none      | yes        | 5 %, 10 %         | 0.855        |
| Rush hour              | family    | no         | —                 | 1.00         |
| Rush hour              | over 60s  | yes        | 34 %, 10 %        | 0.594        |

### 2.3 Shopping cart and booking

| ID     | Requirement |
|--------|-------------|
| FR-3.1 | The user shall be able to add several tickets to a shopping cart and pay for them in **a single booking**. |
| FR-3.2 | The user shall be able to remove tickets from the cart and change the number of passengers. |
| FR-3.3 | The cart shall stay available to the user for **7 days** from its creation; after that it expires and is emptied. |
| FR-3.4 | The system shall recalculate the cart total whenever its content or applied discounts change. |
| FR-3.5 | The system shall check seat availability again before confirming the booking. |
| FR-3.6 | After successful payment the system shall create a reservation with a unique booking reference and send a confirmation. |

### 2.4 Reservation management

| ID     | Requirement |
|--------|-------------|
| FR-4.1 | The user shall see all previous and upcoming reservations made through **any booking channel** (web, mobile app, ticket office, call center). |
| FR-4.2 | The user shall be able to **create**, **modify** (date, time, passengers) and **cancel** a reservation. |
| FR-4.3 | Modifying a reservation shall recalculate the price and charge or refund the difference. |
| FR-4.4 | A reservation for a train that has already departed shall not be modifiable or cancellable. |
| FR-4.5 | Cancelling a reservation shall release its seats and start a refund according to the refund policy. |

### 2.5 Customer profile management

| ID     | Requirement |
|--------|-------------|
| FR-5.1 | The user shall be able to **add** (register), **edit** and **view** a customer profile. |
| FR-5.2 | A profile shall store name, email, phone, date of birth, preferred language, saved passengers and rail card. |
| FR-5.3 | Email shall be unique and validated; date of birth shall not be in the future. |
| FR-5.4 | The "over 60s" card shall be accepted only if the holder is at least 60 years old. |

### 2.6 Passenger types, concessions and promotions

| ID     | Requirement |
|--------|-------------|
| FR-6.1 | The system shall support passenger types (adult, child under 16, senior over 60, student, etc.) with their concessions. |
| FR-6.2 | An administrator shall be able to create, edit and deactivate promotions and coupons with validity period and usage limits. |

### 2.7 Multi-language support

| ID     | Requirement |
|--------|-------------|
| FR-7.1 | The user shall be able to select the UI language: **English, Spanish, German, French**. |
| FR-7.2 | The selected language shall be stored in the profile and used for all screens, e-mails and tickets. |
| FR-7.3 | The user shall be able to request an additional language. |
| FR-7.4 | Missing translations shall fall back to English. |

### 2.8 Supplier payments and accounting integration

| ID     | Requirement |
|--------|-------------|
| FR-8.1 | The system shall make **automated supplier payments** on a configured schedule. |
| FR-8.2 | The system shall **reconcile** payments with bookings and report mismatches. |
| FR-8.3 | An authorized user shall be able to make manual **adjustments** with a mandatory reason. |
| FR-8.4 | The system shall export financial data to **SAP**, **Intuit QuickBooks** and **Microsoft AX**. |

## 3. Non-functional requirements

| ID      | Category        | Requirement |
|---------|-----------------|-------------|
| NFR-1   | Performance     | 95 % of search requests shall return results within 2 seconds under normal load. |
| NFR-2   | Performance     | Price calculation shall take less than 200 ms per ticket. |
| NFR-3   | Scalability     | The system shall support at least 10 000 concurrent users and scale horizontally at peak times. |
| NFR-4   | Availability    | The portal shall be available 99.9 % of the time per month, excluding planned maintenance. |
| NFR-5   | Reliability     | A booking shall be atomic: either the payment and the reservation both succeed, or neither does. |
| NFR-6   | Security        | All communication shall use HTTPS (TLS 1.2+). |
| NFR-7   | Security        | Passwords shall be stored hashed; card data shall be handled in a PCI DSS compliant way and never stored in plain text. |
| NFR-8   | Security        | Users shall only see and change their own profiles and reservations. Admin and finance functions require role-based access. |
| NFR-9   | Privacy         | Personal data shall be processed according to GDPR, including the right to export and delete it. |
| NFR-10  | Accuracy        | Prices shall be calculated with decimal (not floating-point) arithmetic and match the pricing rules exactly. |
| NFR-11  | Usability       | A user shall be able to find and book a one-way ticket in no more than 5 steps. |
| NFR-12  | Accessibility   | The web UI shall comply with WCAG 2.1 level AA. |
| NFR-13  | Compatibility   | The portal shall work on the latest two versions of Chrome, Firefox, Safari and Edge, and on mobile screens from 360 px wide. |
| NFR-14  | Localization    | Dates, times and currencies shall be formatted according to the selected language. |
| NFR-15  | Maintainability | Pricing rules shall be configurable without code changes; core pricing logic shall have at least 90 % unit-test coverage. |
| NFR-16  | Interoperability| Integrations with SAP, QuickBooks and Microsoft AX shall use their official APIs and be retried on failure. |
| NFR-17  | Auditability    | All payments, adjustments and reservation changes shall be logged with user and timestamp and kept for 7 years. |
| NFR-18  | Recoverability  | Data shall be backed up daily; recovery point objective (RPO) ≤ 1 hour, recovery time objective (RTO) ≤ 4 hours. |
