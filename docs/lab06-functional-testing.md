# Lab 6 — Functional Testing

1. A **Requirements Traceability Matrix (RTM)** for the user requirements of
   [Lab 1](lab01-requirements.md).
2. **Functional (black-box) test cases** designed with four techniques: Equivalence Class
   Partitioning, Boundary Value Analysis, Decision Table Testing and State Transition Testing.

The test cases are derived from the requirements, not from the code. Each one is also an
automated JUnit test that calls the services of the portal. The test case ID is in its
`@DisplayName`, so it shows up in the test results.

| Technique | Test class | Test case IDs | Executions |
|-----------|------------|---------------|------------|
| Equivalence Class Partitioning | `FunctionalEcpTest` | ECP-01 – ECP-32 | 26 |
| Boundary Value Analysis | `FunctionalBvaTest` | BVA-01 – BVA-43 | 41 |
| Decision Table Testing | `FunctionalDecisionTableTest` | DT1-R1 – R12, DT2-R1 – R5, DT3-R1 – R5 | 22 |
| State Transition Testing | `FunctionalStateTransitionTest` | ST1-T1 – T6, ST1-P1, ST1-N1 – N7, ST2-T1 – T5, ST2-N1 – N3 | 16 |

There are fewer executions than IDs because some tests check several related IDs, for example
ECP-21 – ECP-25 for the coupon classes. Run the tests with `mvn test -Dgroups=functional`, or one
technique with `-Dgroups=ECP`, `BVA`, `DT` or `ST`.

**Common test data** (`FunctionalFixture`):
- **"Now":** 2026-11-10 10:00, a fixed clock.
- **Trains:** all are 200 km long, so the base fare is **20.00 EUR**. The 08:00 train is rush hour and the 12:00 train is saver.
- **Customers:** Maria (30, no rail card) and Georgi (70, "over 60s" card).

## 1. Requirements Traceability Matrix

The RTM links each Lab 1 requirement to the Lab 2 version (v2), the code that implements it, and
the tests that verify it.

Test references:
- **ECP-, BVA-, DT-, ST-:** this lab.
- **TC-:** system test cases of the test plan ([Lab 7](lab07-vvt-plan.md)).
- **S-, P-, R-, B-:** white-box test cases of Lab 3.
- **Unit test classes:** named in the matrix, from Labs 4 and 5.

**Status:**
- ✅ **Tested:** implemented and verified by tests.
- ◐ **Partly:** implemented in part; the missing part is named.
- ✗ **Not implemented:** outside the implemented scope.
- — **Not applicable:** does not apply to a desktop application without a network.

### 1.1 Functional requirements

| Lab 1 | Requirement (short) | v2 | Implemented in | Test cases | Status |
|-------|---------------------|----|----------------|------------|--------|
| FR-1.1 | Search by origin, destination, date | FR-1.1 | `TrainSearch.search` | S-SC1 – S-CC3, ECP-08 – ECP-12, TC-01 | ◐ by destination and earliest departure only |
| FR-1.2 | Trip type one-way, round trip, multi-city | FR-1.2 | `TripType`, `BookingRequest` | R-DC1 – R-CC4, TC-03 | ◐ no multi-city |
| FR-1.3 | Return date not earlier than outbound | FR-1.3 | `TravelPlan` | BVA-40 – BVA-43, TC-03 | ✅ |
| FR-1.4 | Multi-city with 2 to N legs | FR-1.4 | — | — | ✗ |
| FR-1.5 | Advanced search filters | FR-1.5 – 1.8 | `TrainSearch.search` (earliest departure) | BVA in `TrainSearchWhiteBoxTest` | ◐ time filter only |
| FR-1.6 | Reject same origin/destination and past dates | FR-1.11, 1.12 | `ReservationService.create` | ST1-N1 | ◐ past departures only |
| FR-1.7 | Results show times, duration, changes, price | FR-1.9 | `BookingPanel` | TC-01, TC-02 | ◐ departure, distance, free seats; price after selection |
| FR-1.8 | Sortable results | FR-1.10 | `TrainSearch.search` | Additional test in `TrainSearchWhiteBoxTest` | ◐ always sorted by departure |
| FR-1.9 | "No trains found" message | FR-1.13 | `BookingPanel.search` | ECP-10, TC-01 | ✅ |
| FR-2.1 | Distance-based base fare | FR-2.1 | `PriceCalculator.baseFare` | P-SC1 – P-CC3, DT1-R1 | ✅ |
| FR-2.2 | Rush hour: full fare | FR-2.2 | `PriceCalculator.isSaverTime` | ECP-01, ECP-03, BVA-01 – BVA-11 | ✅ |
| FR-2.3 | Saver: 5 % discount | FR-2.3 | `PriceCalculator.isSaverTime` | ECP-02, ECP-04, BVA-01 – BVA-11 | ✅ |
| FR-2.4 | "Over 60s" card: 34 % | FR-2.4 | `PriceCalculator.legPrice` | ECP-06, DT1-R3, R4, R9, R10 | ✅ |
| FR-2.5 | Family card with child: 50 % | FR-2.5 | `PriceCalculator.childFactor` | DT1-R5, R6, R11, R12 | ✅ |
| FR-2.6 | Child without family card: 10 % | FR-2.6 | `PriceCalculator.childFactor` | DT1-R2, R4, R8, R10, TC-02 | ✅ |
| FR-2.7 | At most one rail card | FR-2.8, 2.9 | `CustomerService.update` | ST2-T1 – ST2-N2, TC-05 | ✅ |
| FR-2.8 | Concessions, promotions, coupons at booking | FR-2.10, FR-6.2 – 6.4 | `DiscountService`, `ReservationService.create` | ECP-21 – ECP-30, BVA-23 – BVA-34, TC-09, TC-10 | ✅ |
| FR-2.9 | Reject invalid, expired, used coupons | FR-2.11 | `DiscountService` | ECP-23 – ECP-25, DT3-R1 – R5, TC-10 | ✅ |
| FR-2.10 | Price breakdown before payment | FR-2.12 | `PriceQuote`, `BookingPanel` | TC-09, TC-10 | ◐ trip price, promotion, coupon; not each time/card discount |
| FR-3.1 | Shopping cart, single booking | FR-3.1, 3.3 | `BookingService.book` (one trip) | B-SC2, TC-04 | ◐ no cart; a round trip is one booking |
| FR-3.2 | Remove tickets from cart | FR-3.2 | — | — | ✗ |
| FR-3.3 | Cart kept for 7 days | FR-3.4, 3.5 | — | — | ✗ |
| FR-3.4 | Recalculate total on change | FR-3.6 | `BookingPanel.updatePrice` | TC-02, TC-09 | ◐ for the selected trip, no cart |
| FR-3.5 | Check seats before confirming | FR-3.7, 3.8 | `BookingService.book` | B-SC1 – B-CC4, BVA-35, BVA-36, TC-04 | ✅ |
| FR-3.6 | Reservation with unique reference, confirmation | FR-3.10 | `BookingService`, `BookingPanel` | `BookingServiceWhiteBoxTest`, TC-04 | ◐ confirmation on screen, no e-mail |
| FR-4.1 | See previous and upcoming, all channels | FR-4.1 | `ReservationService.previous`, `upcoming` | ECP-31, ST1-T3 – T6, TC-06 | ✅ |
| FR-4.2 | Create, modify, cancel a reservation | FR-4.2, 4.4 | `ReservationService` | ST1-T1 – T3, ST1-P1, TC-04, TC-07, TC-08 | ✅ |
| FR-4.3 | Modify: recalculate, charge or refund | FR-4.3 | `ReservationService.change` | DT2-R5, TC-07 | ✅ amount only, no real payment |
| FR-4.4 | No change after departure | FR-4.7 | `ReservationService.canChange` | BVA-37 – BVA-39, DT2-R3, ST1-N4 – N7 | ✅ |
| FR-4.5 | Cancel: release seats, refund | FR-4.5, 4.6 | `ReservationService.cancel` | ST1-T3, ST1-P1, TC-08 | ✅ amount only, no real payment |
| FR-5.1 | Add, edit, view a profile | FR-5.1 – 5.3 | `CustomerService` | `CustomerServiceTest`, TC-05 | ✅ e-mail cannot be edited |
| FR-5.2 | Profile data | FR-5.1 | `CustomerProfile` | TC-05 | ◐ no saved passengers |
| FR-5.3 | Unique valid e-mail, date of birth not in future | FR-5.4, 5.5 | `CustomerService` | ECP-13 – ECP-17, BVA-15 – BVA-17, TC-05 | ✅ |
| FR-5.4 | "Over 60s" card from age 60 | FR-5.6 | `CustomerService` | ECP-18 – ECP-20, BVA-12 – BVA-14, ST2-N3, TC-05 | ✅ |
| FR-6.1 | Passenger types | FR-6.1 | `PassengerType` | ECP-29, ECP-30, TC-09 | ◐ adult, child, senior; no student |
| FR-6.2 | Administer promotions and coupons | FR-6.2, 6.3 | `DiscountService`, `PromotionsPanel` | BVA-18 – BVA-28, `PortalPanelTest` | ◐ add and deactivate; no edit, no admin role |
| FR-7.1 | Choose UI language | FR-7.1 | `Language` in profile | TC-05 | ◐ stored only; UI in English |
| FR-7.2 | Language used everywhere | FR-7.2, 7.3 | — | — | ✗ |
| FR-7.3 | Request another language | FR-7.4 | — | — | ✗ |
| FR-7.4 | Fallback to English | FR-7.5 | — | — | ✗ |
| FR-8.1 – 8.4 | Supplier payments, reconciliation, export | FR-8.1 – 8.5 | — | — | ✗ |

### 1.2 Non-functional requirements

| Lab 1 | Requirement (short) | Test cases | Status |
|-------|---------------------|------------|--------|
| NFR-1, NFR-2 | Response times | — | ✗ not measured |
| NFR-3, NFR-4 | Concurrent users, availability | — | — desktop application |
| NFR-5 | Atomic booking | `ReservationServiceTest` (failed booking uses no coupon), BVA-36 | ◐ no real payment |
| NFR-6, NFR-7 | HTTPS, password hashing, card data | — | — no network, passwords or cards |
| NFR-8 | Users see only their own data | ECP-31, ECP-32, DT2-R1 | ◐ reservations; no log-in or roles |
| NFR-9 | GDPR export and deletion | — | ✗ |
| NFR-10 | Decimal arithmetic, exact prices | DT1, BVA-32 – BVA-34, rounding tests | ✅ |
| NFR-11 | Book in at most 5 steps | TC-04 (4 steps) | ✅ by inspection |
| NFR-12, NFR-13 | Accessibility, browsers | — | — desktop application, not tested |
| NFR-14 | Localised formats | — | ✗ |
| NFR-15 | Configurable pricing; ≥ 90 % unit-test coverage | JaCoCo: 100 % lines and branches | ◐ coverage met; rules are constants in the code |
| NFR-16 – NFR-18 | Integrations, audit log, backups | — | ✗ / — |

### 1.3 Summary

| Status | Functional (41 rows; FR-8.1 – 8.4 in one row) | Non-functional (18) |
|--------|----------------------|---------------------|
| ✅ Tested | 20 | 2 |
| ◐ Partly | 14 | 3 |
| ✗ Not implemented | 7 | 6 |
| — Not applicable | 0 | 7 |

All requirements that the portal implements, in full or in part, have at least one test case.
The ✗ rows are outside the implemented scope; see the known limitations in
[lab05-refactoring.md](lab05-refactoring.md#known-limitations).

## 2. Equivalence Class Partitioning

The input domain is split into classes whose values the system should treat the same way. One
representative value per class is tested.

| Input | Valid classes | Invalid classes | Requirement |
|-------|---------------|-----------------|-------------|
| Departure time | EC1 00:00–09:29, EC2 09:30–16:00, EC3 16:01–19:30, EC4 19:31–23:59 | — (the GUI rejects text that is not a time, TC-01) | FR-2.2, FR-2.3 |
| Rail card (no child) | none, over 60s, family | — | FR-2.4, FR-2.5 |
| Destination | existing, existing in another letter case, without trains | empty, missing | FR-1.1, FR-1.9 |
| E-mail | `name@domain.tld` | no @, no domain ending, contains space, empty | FR-5.3 |
| Age with "over 60s" card | 60 or older | below 60, born in the future | FR-5.4 |
| Coupon code | none, valid | unknown, expired, used | FR-2.8, FR-2.9 |
| Promotion percentage | above 0 and at most 100 | 0 or less, above 100 | FR-6.2 |
| Passenger type for a senior promotion | senior | other types (no discount) | FR-6.1 |
| Reservation owner | own reservation | another customer's reservation | NFR-8 |

| ID | Class | Input | Expected result |
|----|-------|-------|-----------------|
| ECP-01 | morning rush hour | 06:00, no card | 20.00 |
| ECP-02 | day saver | 12:00 | 19.00 |
| ECP-03 | evening rush hour | 18:00 | 20.00 |
| ECP-04 | evening saver | 21:00 | 19.00 |
| ECP-05 | no card | 08:00 | 20.00 |
| ECP-06 | over 60s | 08:00 | 13.20 |
| ECP-07 | family, no child | 08:00 | 20.00 |
| ECP-08 | existing destination | "Plovdiv" | 4 trains |
| ECP-09 | other letter case | "PLOVDIV" | 4 trains |
| ECP-10 | destination without trains | "Varna" | no trains |
| ECP-11 | empty destination | "" | rejected |
| ECP-12 | missing destination | null | rejected |
| ECP-13 | valid e-mail | new@example.com | registered |
| ECP-14 – 17 | invalid e-mail | new.example.com, new@example, "ne w@example.com", "" | "Invalid e-mail address" |
| ECP-18 | age below 60 | 30 | "Over 60s rail card requires age 60 or older" |
| ECP-19 | age 60 or older | 70 | accepted |
| ECP-20 | born in the future | –1 | "Invalid date of birth" |
| ECP-21 | no coupon | — | 20.00 |
| ECP-22 | valid coupon | VALID (5.00) | 15.00 |
| ECP-23 | unknown coupon | NOPE | "Coupon code is unknown" |
| ECP-24 | expired coupon | OLD | "Coupon has expired" |
| ECP-25 | used coupon | USED | "Coupon has already been used" |
| ECP-26 | percentage ≤ 0 | –5 | rejected |
| ECP-27 | valid percentage | 25 | accepted |
| ECP-28 | percentage > 100 | 150 | rejected |
| ECP-29 | senior with senior promotion (10 %) | SENIOR | 18.00 |
| ECP-30 | other type | ADULT | 20.00 |
| ECP-31 | own reservations | Maria | only Maria's reservation listed |
| ECP-32 | another customer's reservation | Georgi cancels Maria's | "Reservation not found" |

## 3. Boundary Value Analysis

For each boundary, the test uses the value on the boundary and its neighbours on both sides. Most
errors are an off-by-one: `<` instead of `<=`.

| ID | Boundary | Input | Expected |
|----|----------|-------|----------|
| BVA-01 | start of day | 00:00 | 20.00 |
| BVA-02 – 04 | start of saver 09:30 | 09:29 / 09:30 / 09:31 | 20.00 / 19.00 / 19.00 |
| BVA-05 – 07 | end of saver 16:00 | 15:59 / 16:00 / 16:01 | 19.00 / 19.00 / 20.00 |
| BVA-08 – 10 | end of rush hour 19:30 | 19:29 / 19:30 / 19:31 | 20.00 / 20.00 / 19.00 |
| BVA-11 | end of day | 23:59 | 19.00 |
| BVA-12 – 14 | 60th birthday, "over 60s" card | birthday tomorrow / today / yesterday | rejected / accepted / accepted |
| BVA-15 – 17 | date of birth not in the future | yesterday / today / tomorrow | accepted / accepted / rejected |
| BVA-18 – 22 | promotion percentage (0, 100] | 0 / 0.01 / 99.99 / 100 / 100.01 | rejected / ok / ok / ok / rejected |
| BVA-23 – 26 | promotion period, today 2026-11-10 | starts tomorrow / starts today / ends today / ended yesterday | 20.00 / 18.00 / 18.00 / 20.00 |
| BVA-27 – 28 | maximum uses 2 | after 1 use / after 2 uses | 18.00 / 20.00 |
| BVA-29 – 31 | coupon valid until | yesterday / today / tomorrow | "Coupon has expired" / 15.00 / 15.00 |
| BVA-32 – 34 | coupon value vs. price 20.00 | 19.99 / 20.00 / 20.01 | 0.01 / 0.00 / 0.00 |
| BVA-35 – 36 | free seats | 1 / 0 | booked / "No free seat on the selected train" |
| BVA-37 – 39 | departure 2026-11-11 08:00 | now 07:59 / 08:00 / 08:01 | cancel ok / rejected / rejected |
| BVA-40 – 43 | return after outbound (08:00) | day before / same day 08:00 / same day 08:01 / next day 07:00 | rejected / rejected / ok / ok |

## 4. Decision Table Testing

Each column (rule) is one combination of conditions and gives one test case. A "–" means that the
condition does not matter for that rule.

### DT-1: ticket price (FR-2.2 – FR-2.6)

| Condition / action | R1 | R2 | R3 | R4 | R5 | R6 | R7 | R8 | R9 | R10 | R11 | R12 |
|--------------------|----|----|----|----|----|----|----|----|----|-----|-----|-----|
| C1 saver time | N | N | N | N | N | N | Y | Y | Y | Y | Y | Y |
| C2 rail card | none | none | 60+ | 60+ | family | family | none | none | 60+ | 60+ | family | family |
| C3 with child | N | Y | N | Y | N | Y | N | Y | N | Y | N | Y |
| A1 saver −5 % | | | | | | | X | X | X | X | X | X |
| A2 card −34 % | | | X | X | | | | | X | X | | |
| A3 family −50 % | | | | | | X | | | | | | X |
| A4 child −10 % | | X | | X | | | | X | | X | | |
| **Price (EUR)** | 20.00 | 18.00 | 13.20 | 11.88 | 20.00 | 10.00 | 19.00 | 17.10 | 12.54 | 11.29 | 19.00 | 9.50 |

All combinations are possible: 2 × 3 × 2 = 12 rules. R5 and R11 show a case that is easy to miss:
a family card **without** a child gives no discount.

### DT-2: change a reservation (FR-4.2, FR-4.4, NFR-8)

| Condition / action | R1 | R2 | R3 | R4 | R5 |
|--------------------|----|----|----|----|----|
| C1 reservation belongs to the customer | N | Y | Y | Y | Y |
| C2 reservation is active | – | N | Y | Y | Y |
| C3 train has not departed | – | – | N | Y | Y |
| C4 new train has a free seat | – | – | – | N | Y |
| "Reservation not found" | X | | | | |
| "The reservation is cancelled" | | X | | | |
| "The train has already departed" | | | X | | |
| "No free seat on the selected train" | | | | X | |
| Change done, difference charged or refunded | | | | | X |

### DT-3: coupon at booking (FR-2.8, FR-2.9)

| Condition / action | R1 | R2 | R3 | R4 | R5 |
|--------------------|----|----|----|----|----|
| C1 code entered | N | Y | Y | Y | Y |
| C2 code exists | – | N | Y | Y | Y |
| C3 already used | – | – | Y | N | N |
| C4 expired | – | – | – | Y | N |
| Full price, no coupon | X | | | | |
| "Coupon code is unknown" | | X | | | |
| "Coupon has already been used" | | | X | | |
| "Coupon has expired" | | | | X | |
| 5.00 EUR deducted | | | | | X |

R3 is tested with a coupon that is both used **and** expired. The "used" message has priority.

## 5. State Transition Testing

### ST-1: reservation life cycle (FR-4.1, FR-4.2, FR-4.4)

![State transition diagram of a reservation](../visualizations/lab06-reservation-states.svg)

**State table:** a "–" means the event is rejected and the state does not change.

| State \ Event | create | change | cancel | first train departs | last train departs |
|---------------|--------|--------|--------|---------------------|--------------------|
| (none) | ACTIVE (T1) | – | – | – | – |
| ACTIVE | – | ACTIVE (T2) | CANCELLED (T3) | one-way: COMPLETED (T4); round trip: TRAVELLING (T5) | — |
| TRAVELLING | – | – (N4) | – (N5) | — | COMPLETED (T6) |
| COMPLETED | – | – (N6) | – (N7) | — | — |
| CANCELLED | – | – (N2) | – (N3) | stays CANCELLED | stays CANCELLED |

The state is observed as the customer sees it: the status, whether change and cancel are possible,
and whether the reservation is listed as upcoming or previous.

| ID | Start state | Event | Expected |
|----|-------------|-------|----------|
| ST1-T1 | (none) | create for tomorrow 08:00 | ACTIVE |
| ST1-T2 | ACTIVE | change to the 12:00 train | ACTIVE |
| ST1-T3 | ACTIVE | cancel | CANCELLED |
| ST1-T4 | ACTIVE, one-way | clock reaches 08:00 | COMPLETED |
| ST1-T5 | ACTIVE, round trip | clock reaches 08:00 | TRAVELLING |
| ST1-T6 | TRAVELLING | clock reaches 18:00 (return) | COMPLETED |
| ST1-P1 | (none) | create → change → change → cancel | CANCELLED, all seats free again |
| ST1-N1 | (none) | create for a train that left today at 08:00 | "The selected train has already departed" |
| ST1-N2, N3 | CANCELLED | change, cancel | "The reservation is cancelled" |
| ST1-N4, N5 | TRAVELLING | change, cancel | "The train has already departed" |
| ST1-N6, N7 | COMPLETED | change, cancel | "The train has already departed" |

All 6 valid transitions are covered (0-switch coverage), and all 7 invalid event–state pairs.

### ST-2: rail card in the profile (FR-2.7, FR-5.4)

States: **NONE**, **OVER_60S**, **FAMILY**. The customer is 70 years old, except in ST2-N3.

| ID | Start state | Event | Expected |
|----|-------------|-------|----------|
| ST2-T1 | NONE | add over 60s | OVER_60S |
| ST2-T2 | OVER_60S | remove card | NONE |
| ST2-T3 | NONE | add family | FAMILY |
| ST2-T4 | FAMILY | remove card | NONE |
| ST2-T5 | OVER_60S | save the same card | OVER_60S |
| ST2-N1 | OVER_60S | change to family | "You can only hold one type of rail card", stays OVER_60S |
| ST2-N2 | FAMILY | change to over 60s | same message, stays FAMILY |
| ST2-N3 | NONE, age 59 | add over 60s (guard: age ≥ 60) | "Over 60s rail card requires age 60 or older" |

## 6. Results

All 105 functional test executions pass. These tests found **no new defects**. The defects found
earlier, during the Lab 5 code review, are listed in the test plan
([lab07-vvt-plan.md](lab07-vvt-plan.md), section 5).
