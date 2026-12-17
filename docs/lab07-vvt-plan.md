# Validation, Verification, and Testing Plan

**Railway Ticketing Portal**

## Revision Sheet

| Release No. | Date | Revision Description |
|-------------|------|----------------------|
| Rev. 0 | 2026-11-28 | First version for the Railway Ticketing Portal, release 1.0-SNAPSHOT |

## Table of Contents

1. [General Information](#10-general-information)
2. [Test Evaluation](#20-test-evaluation)
3. [Testing Characteristics](#30-testing-characteristics)
4. [Test Description](#40-test-description): TC-01 to TC-10
5. [Test Results and Defects](#50-test-results-and-defects)

---

## 1.0 General Information

### 1.1 Purpose

This plan describes how the Railway Ticketing Portal is verified, validated and tested:

- **Verification** ("are we building the product right?"): checks that each work product matches its
  specification. Examples are the requirements review against a quality checklist, white-box unit tests
  with coverage measurement, and code review.
- **Validation** ("are we building the right product?"): checks that the system does what its users
  need. Examples are black-box functional tests derived from the user requirements, and system test
  cases run through the user interface.

The plan names what is tested and how, the test data and environment, the pass/fail and acceptance
criteria, and the test cases TC-01 to TC-10. It also records the results of the test run of 2026-11-28.

### 1.2 Scope

**In scope:** the functions implemented in release 1.0-SNAPSHOT.

| Area | Functions |
|------|-----------|
| Train search | Search by destination and earliest departure time; return trains for a round trip |
| Pricing | Distance-based fare; rush hour and saver times; "over 60s" and family rail cards; child discount; one-way and round trip |
| Booking | Booking with a seat check; unique booking reference |
| Customer profiles | Register, edit and view a profile; rail card rules |
| Reservation management | View upcoming and previous reservations; modify; cancel |
| Discounts | Passenger types (adult, child, senior); promotions per passenger type; discount coupons |

**Out of scope:** functions that are not implemented, namely shopping cart, multi-city trips,
translated user interface, supplier payments and accounting export. Also out of scope are real
payments and e-mail, log-in and roles, and the non-functional requirements on performance,
availability, security of a network service, accessibility and backups. The full list with reasons
is in the Requirements Traceability Matrix ([lab06-functional-testing.md](lab06-functional-testing.md), section 1).

### 1.3 System Overview

The Railway Ticketing Portal is a desktop application for searching trains, calculating ticket
prices and managing railway reservations. A customer selects a destination and an earliest departure
time, chooses a train (and a return train for a round trip), and sees the price with all discounts. The
customer can then book the ticket, and later view, change or cancel the reservation. An
administrator tab manages promotions and discount coupons.

| Item | Description |
|------|-------------|
| Responsible organization | Software Testing course, FDIBA, Technical University of Sofia (course project) |
| System name | Railway Ticketing Portal |
| System code | `railway-ticketing`, version 1.0-SNAPSHOT (Maven artifact) |
| System category | Major application: it handles personal data (name, e-mail, phone, date of birth) and prices, which need protection and exact calculation |
| Operational status | Under development |
| Environment | Java 21 desktop application (Swing). Data is kept in memory and created at start-up from a sample data set |
| Special conditions | Dates in the sample data are relative to the current date. The domain logic takes the current time from an injected clock, so tests can fix "now" |

**Architecture:**

```
GUI (PortalPanel: Book tickets | My reservations | Customer profile | Promotions and coupons)
   │
RailwayServices ── TrainSearch, PriceCalculator, BookingService (SeatInventory),
                   CustomerService, DiscountService, ReservationService
```

### 1.4 Project References

| Reference | Document |
|-----------|----------|
| User requirements | [lab01-requirements.md](lab01-requirements.md), Gherkin features in `features/` |
| Requirements review and v2 | [lab02-requirements-review.md](lab02-requirements-review.md), [lab02-requirements-v2.md](lab02-requirements-v2.md) |
| White-box test design | [lab03-white-box-testing.md](lab03-white-box-testing.md) |
| Unit tests | [lab04-unit-testing.md](lab04-unit-testing.md) |
| Refactoring and new functions | [lab05-refactoring.md](lab05-refactoring.md) |
| Functional test design and RTM | [lab06-functional-testing.md](lab06-functional-testing.md) |
| Test execution report | [lab07-test-report.md](lab07-test-report.md) (generated) |
| Template | Validation, Verification, and Testing Plan Template and Checklist, Rev. 1 |
| Tools | JUnit 5.13, Mockito 5.23, JaCoCo 0.8.13, Maven 3.10 |

### 1.5 Acronyms and Abbreviations

| Term | Meaning |
|------|---------|
| VVT | Validation, Verification, and Testing |
| RTM | Requirements Traceability Matrix |
| TC | Test case (system level, TC-01 to TC-10) |
| SUT | System under test |
| GUI | Graphical user interface |
| FR / NFR | Functional / non-functional requirement |
| ECP / BVA | Equivalence Class Partitioning / Boundary Value Analysis |
| DT / ST | Decision Table Testing / State Transition Testing |
| SC / DC / CC | Statement / Decision / Condition coverage |
| CFG | Control flow graph |
| Headless | Running GUI components without a window, used for automated GUI tests |
| Expected result | The result defined by the requirement or test case |
| Actual result | The result observed during test execution |

---

## 2.0 Test Evaluation

### 2.1 Requirements Traceability Matrix

The **full RTM** links all 62 Lab 1 requirements to the code and to every test case. It is in
[lab06-functional-testing.md](lab06-functional-testing.md), section 1.

The table below traces the **functions in scope** to the system test cases of this plan. It also
lists the lower-level tests that verify the same function.

| Function | Requirements (v2) | System test cases | Other tests |
|----------|-------------------|-------------------|-------------|
| F1 Train search | FR-1.1, FR-1.13 | TC-01 | S-SC1 – S-CC3, ECP-08 – ECP-12 |
| F2 Pricing | FR-2.1 – FR-2.7 | TC-02, TC-03 | P-*, R-*, ECP-01 – ECP-07, BVA-01 – BVA-11, DT1-R1 – R12 |
| F3 Booking | FR-3.3, FR-3.7, FR-3.8, FR-1.3 | TC-03, TC-04 | B-*, BVA-35, BVA-36, BVA-40 – BVA-43 |
| F4 Customer profile | FR-5.1 – FR-5.6, FR-2.8, FR-2.9 | TC-05 | ECP-13 – ECP-20, BVA-12 – BVA-17, ST2-* |
| F5 Reservation management | FR-4.1 – FR-4.7 | TC-06, TC-07, TC-08 | DT2-R1 – R5, ST1-*, BVA-37 – BVA-39 |
| F6 Passenger types and promotions | FR-6.1 – FR-6.4 | TC-09 | ECP-29, ECP-30, BVA-18 – BVA-28 |
| F7 Discount coupons | FR-2.10, FR-2.11, FR-2.12 | TC-10 | ECP-21 – ECP-25, BVA-29 – BVA-34, DT3-R1 – R5 |

### 2.2 Test Evaluation Criteria

**A test case passes** when every actual result equals the expected result, with no tolerance for
prices (see 3.6.1.1), and no unhandled exception occurs.

**A test case fails** when:
- an actual result differs from the expected result;
- a step cannot be completed;
- the application shows an error that is not expected;
- the application shows no message where one is expected.

**A test case is blocked** when a precondition cannot be met, for example when the application does
not start.

**Defect severity:**

| Severity | Meaning | Example |
|----------|---------|---------|
| Critical | Wrong money or lost data in the main flow; crash | Wrong ticket price; a booked seat not taken; refund of the wrong amount |
| Major | A function does not work as required, but the main flow still works | A rule that should reject an input accepts it |
| Minor | A message or display problem without wrong data | Confirmation message disappears |
| Trivial | Cosmetic or documentation problem | Wrong figure in a document |

**Exit criteria for a test run:**
1. All automated tests pass (`mvn test`: 0 failures, 0 errors).
2. All system test cases TC-01 to TC-10 pass.
3. Line and branch coverage of the domain package `softwaretesting.railway` is at least 90 % (NFR-20).
4. No open Critical or Major defect.

### 2.3 User System Acceptance Criteria

The portal is accepted as fit for use when a customer can:

1. find the trains to a destination from a chosen time (TC-01);
2. see the correct price for every combination of time, rail card and child, for one-way and round trips (TC-02, TC-03);
3. book a ticket, and is stopped when the train is full (TC-04);
4. register and edit a profile with the rules for e-mail, age and rail cards enforced (TC-05);
5. see, change and cancel their reservations, with the correct charge or refund and no change after departure (TC-06 – TC-08);
6. receive the promotion for their passenger type and use a valid coupon once (TC-09, TC-10).

In addition:
- no Critical or Major defect is open;
- the product owner accepts the documented limitations ([lab05-refactoring.md](lab05-refactoring.md#known-limitations)).

---

## 3.0 Testing Characteristics

### 3.1 Testing Conditions

| Item | Value |
|------|-------|
| Hardware and OS | Desktop or laptop; macOS, Windows or Linux |
| Runtime | Java 21 (tested with Temurin 21.0.12.1) |
| Build tool | Apache Maven 3.10 |
| Test tools | JUnit 5.13, Mockito 5.23, JaCoCo 0.8.13 |
| Build under test | `railway-ticketing` 1.0-SNAPSHOT, compiled with `mvn compile` |

Testing does **not** use production data. Two kinds of test input are used.

**1. Sample data set** (`SampleData`), loaded when the application starts. Manual and system tests use it.

| Data | Values |
|------|--------|
| Customers | `maria@example.com`: Maria Ivanova, 34, no rail card. `georgi@example.com`: Georgi Petrov, 67, "over 60s" card |
| Trains Sofia → Plovdiv (156 km) | IC101 07:10, IC103 12:00, R105 17:30 (no free seats), IC107 20:15 |
| Trains Plovdiv → Sofia (156 km) | IC102 09:40, IC104 18:05 |
| Other trains | to Burgas, to Varna, and back to Sofia |
| Promotions | "Senior autumn offer": 10 % for seniors. "Kids travel": 15 % for children. Both valid from 7 days ago to 30 days ahead, 100 uses |
| Coupon | `WELCOME5`: 5.00 EUR, valid for 30 days, not used |
| Reservations of Maria | RT-000001: IC103 in 3 days, web, active, 14.82 EUR. RT-000002: IC203 in 5 days, ticket office, cancelled |

**2. Test-specific data** in the automated tests:
- a fixed clock, 2026-11-10 10:00;
- trains of 200 km, so the base fare is 20.00 EUR;
- prepared coupons and promotions.

This makes expected results independent of the day the tests run.

### 3.2 Extent of Testing

| Level / type | Technique | What | Number of tests |
|--------------|-----------|------|-----------------|
| Static (verification) | Review with checklist, automated linter | Requirements v1 and v2 | 62 + 84 requirements |
| Unit, white-box | Statement, decision and condition coverage | `search`, `legPrice`, `tripPrice`, `book` | 33 test cases |
| Unit | Equivalence classes, boundaries, mocks | Lab 5 services: customers, discounts, reservations | 86 |
| Functional, black-box (validation) | ECP, BVA, decision tables, state transitions | Services, against the requirements | 105 executions (119 test case IDs) |
| System, through the GUI | Use-case based | TC-01 – TC-10 with the sample data | 10 |
| GUI | Scenario | All tabs of the portal | 12 |
| Regression | Re-running all of the above | After every change | 311 in total |

**Coverage of the test run of 2026-11-28:**
- domain package: **100 %** of lines (409 / 409) and branches (176 / 176);
- GUI package without the launcher and screenshot tool: 92 % of lines and 74 % of branches.

A manual mutation check found that 15 of 15 deliberately inserted defects were detected by the tests
([lab05-refactoring.md](lab05-refactoring.md), section 4).

**Limited testing and rationale:**
- **Performance NFRs** (response times, 10,000 users) are not tested. A single-user desktop application with in-memory data cannot show the behaviour of the planned web service.
- **Security and accessibility NFRs** belong to that web service and are not tested either.
- **The GUI** is tested through the same components a user operates, but without a window. Each test case should therefore also be run once by hand; the result is recorded in section 5.1.

### 3.3 Data Recording

**For each execution of a test case:**

| Field | Example |
|-------|---------|
| Test case ID | TC-04 |
| Build / version | 1.0-SNAPSHOT |
| Date and time | 2026-11-28 |
| Tester | name, or "automated" |
| Preconditions met | yes |
| Test data used | Maria; IC103; no coupon |
| Actual result | "Booking RT-000003 confirmed. Total: 14.82 EUR" |
| Status | Passed / Failed / Blocked / Not Run |
| Defect ID | DEF-xx, if failed |
| Evidence | Screenshot, Surefire report, booking reference |

**Automated tests** record their results without manual work:
- Surefire XML reports in `target/surefire-reports/`;
- the JaCoCo coverage report in `target/site/jacoco/index.html`;
- a summary generated from them: [lab07-test-report.md](lab07-test-report.md).

**For each defect:** ID, title, severity, affected requirement, steps to reproduce, expected and actual
result, status (open / fixed / verified), and the regression test that now covers it.

The portal has no passwords. Screenshots contain only sample personal data.

### 3.4 Testing Constraints

- **No real services:** there is no real railway timetable, seat reservation, payment or e-mail service. Seat availability and charges/refunds are checked only within the portal's own data and calculations.
- **No persistent data:** data is lost when the application closes. Every manual test starts from the same sample data.
- **Seats per train number:** seats are counted per train, not per train and date (known limitation).
- **Departures:** the real clock cannot be moved in manual tests. Behaviour at and after a departure is therefore tested only by the automated tests with a fixed clock (BVA-37 – BVA-39, ST1-T4 – T6, ST1-N4 – N7).
- **Single user, no log-in:** the customer is selected from a list.
- **Personnel and time:** one tester, within the course schedule.

### 3.5 Test Progression

Testing moves from the inside out. Each level starts only when the previous level passes, so a failure
points to a smaller area:

1. **Static testing:** review of the requirements (Lab 2). Entry: requirements written. Exit: no open checklist findings.
2. **Unit testing, white-box:** SC, DC and CC test cases for the core functions (Labs 3 and 4).
3. **Unit testing of the other services** (Lab 5).
4. **Functional testing, black-box:** ECP, BVA, DT and ST against the requirements (Lab 6).
5. **System testing:** TC-01 to TC-10 through the GUI, automated and by hand (this plan).
6. **Recording and evaluation:** results and defects (section 5).
7. **Regression:** after each fix or refactoring, the **whole** automated suite is run again (`mvn test`). For example, the Lab 5 refactoring was accepted only after the unchanged Lab 4 tests passed.

### 3.6 Test Evaluation

The recorded actual results are compared with the expected results of each test case:

- **Automated tests** compare automatically; a difference fails the test and shows the expected and actual value.
- **Manual executions** are compared by the tester against the expected results in section 4.

For every failure, the cause is analysed:
- **Defect in the code:** a DEF record is created with its severity.
- **Wrong expected result:** the test case is corrected, and the reason is noted.
- **Environment problem:** the execution is marked as Blocked.

#### 3.6.1 Test Data Criteria

Test data must contain:

1. at least one **valid representative of every equivalence class** of each input (ECP);
2. the **value on every boundary and its two neighbours** (BVA): departure times, age 60, dates, percentages, coupon values, seats, departure moments;
3. **every rule of the decision tables** for pricing, changing a reservation and coupons;
4. every **valid transition and every invalid event** of the reservation and rail card state machines;
5. **invalid input** for every field that checks input: e-mail, time and date text, coupon code, percentage.

##### 3.6.1.1 Tolerance

**Prices must match exactly, to the cent (tolerance 0.00 EUR).** The portal calculates with decimal
numbers and rounds once, half-up, to 0.01 EUR (NFR-13). A correct result therefore never differs
from the expected value. Any difference, even 0.01 EUR, is a defect in the pricing rules or the
rounding.

Other outputs must also match exactly: the list of trains, their order, messages, reservation status,
and seat counts.

##### 3.6.1.2 System Breaks

- **Unhandled exception or frozen application during a test case:** the test case is Failed. The steps, data and error are recorded, and the application is restarted.
- **Application does not start:** all remaining test cases are Blocked until the cause is fixed.
- **Restarting** resets the data to the sample data set. The interrupted test case and any test case that depends on its data are repeated from the start.
- **Allowed system breaks:** zero. A single unhandled exception fails the test run (exit criteria 1 and 2 in 2.2).

#### 3.6.2 Test Data Reduction

The raw results are reduced automatically, then checked by hand:

1. `mvn test` produces one Surefire XML file per test class and the JaCoCo data.
2. `softwaretesting.testreport.UnitTestReport` reads the XML files and writes a summary per class:
   tests, passed, failed, skipped ([lab07-test-report.md](lab07-test-report.md)).
3. The tester adds the manual executions of TC-01 to TC-10 (section 5.1).
4. Defects are grouped by severity and requirement (section 5.2).

Only the evidence needed to reproduce a result is kept: the report, the screenshot, and the booking
reference.

---

## 4.0 Test Description

### Overall Test/Function Matrix

| Function / Test | TC-01 | TC-02 | TC-03 | TC-04 | TC-05 | TC-06 | TC-07 | TC-08 | TC-09 | TC-10 |
|-----------------|-------|-------|-------|-------|-------|-------|-------|-------|-------|-------|
| F1 Train search | X | X | X | X | | | | | X | X |
| F2 Pricing | | X | X | X | | | X | X | X | X |
| F3 Booking | | | X | X | | | | | | X |
| F4 Customer profile | | X | | | X | | | | | |
| F5 Reservation management | | | | | | X | X | X | | |
| F6 Passenger types and promotions | | | | | | | | | X | |
| F7 Discount coupons | | | | | | | | | | X |

### 4.0 Common Procedures

These apply to every test case below. Each test case lists only what is specific to it.

**Setup:**
- Java 21 and Maven are installed.
- In the project folder, `mvn -q compile` finishes without errors.

**Initialization:** start a **fresh** portal for each test case:

```bash
java -cp target/classes softwaretesting.railway.gui.BookingApp
```

The window "Railway Ticketing Portal" opens with the customer `maria@example.com` selected and the tab
"Book tickets" shown. A fresh start resets all data to the sample data set (3.1).

**Procedure for every test case:**
1. Do the input commands in order.
2. After each step with an expected result, compare the actual result.
3. Record the outcome as described in 3.3.

**Termination:**
1. Record the result and, for a failure, a screenshot.
2. Close the window. The data is discarded, so the next test case starts clean.

**Means of control:** every test case is run in two ways.

| Way | How |
|-----|-----|
| **Manually** | By a tester through the GUI |
| **Automatically** | By a JUnit test with the same steps on the same panels (`SystemTestCasesTest`, `mvn test -Dgroups=system`) |

The automated run is the regression check. The manual run also checks what automation cannot see:
layout, readability and the real window.

---

### 4.1 TC-01 – Search Trains by Destination and Time

**4.1.1 System Functions:** F1 train search by destination and earliest departure; ordering by
departure time; the "no trains found" message; checking the time format.

**4.1.2 Test/Function Relationships:** verifies FR-1.1 and FR-1.13 (v2). Related tests: S-SC1 – S-CC3,
ECP-08 – ECP-12. Automated: `SystemTestCasesTest.tc01Search`.

**4.1.3 Means of Control:** manual through the GUI, and automated (see 4.0).

**4.1.4 Test Data**

*4.1.4.1 Input Data*

| Step | Destination | Earliest departure | Class |
|------|-------------|--------------------|-------|
| A | Plovdiv | 09:00 | valid, trains found |
| B | Varna | 22:00 | valid, no train that late |
| C | Plovdiv | `9 o'clock` | invalid time format |

*4.1.4.2 Input Commands*
1. In "Book tickets", choose **Plovdiv** in "Destination", type `09:00` in "Earliest departure (HH:mm)", and click **Search**.
2. Choose **Varna**, type `22:00`, and click **Search**.
3. Choose **Plovdiv**, type `9 o'clock`, and click **Search**.

*4.1.4.3 Output Data*

After step 1, the table "Outbound trains" shows exactly three rows, in this order:

| Train | From | To | Departure | Distance (km) | Free seats |
|-------|------|----|-----------|---------------|------------|
| IC103 | Sofia | Plovdiv | 12:00 | 156 | 24 |
| R105 | Sofia | Plovdiv | 17:30 | 156 | 0 |
| IC107 | Sofia | Plovdiv | 20:15 | 156 | 60 |

IC101 (07:10) is **not** shown, because it departs before 09:00.

*4.1.4.4 Output Notification*
- After step 2, the status line says **"No trains found"** and the table is empty.
- After step 3, it says **"Enter the time as HH:mm, for example 09:30"**.

**4.1.5 Test Procedures:** as in 4.0. *Preparation:* none beyond the common initialization.

---

### 4.2 TC-02 – One-Way Ticket Price with Dynamic Pricing

**4.2.1 System Functions:**
- F2: distance-based fare (0.10 EUR/km), rush hour and saver times, child discount, "over 60s" card;
- F4: the selected customer's rail card is used.

**4.2.2 Test/Function Relationships:** verifies FR-2.1 – FR-2.7. Related: DT1-R1 – R12,
BVA-01 – BVA-11. Automated: `SystemTestCasesTest.tc02OneWayPrice`.

**4.2.3 Means of Control:** manual and automated.

**4.2.4 Test Data**

*4.2.4.1 Input Data*: customer Maria (no card), then Georgi ("over 60s" card). Destination Plovdiv,
earliest departure 07:00. Trains IC101 (07:10, rush hour) and IC103 (12:00, saver). Base fare
156 km × 0.10 = 15.60 EUR.

*4.2.4.2 Input Commands*
1. Search **Plovdiv** from `07:00`.
2. Select **IC101**.
3. Select **IC103**.
4. Tick **"Travelling with a child under 16"**.
5. In "Customer" at the top, choose **georgi@example.com**. The rail card changes to "Over 60s".
6. Untick the child box.

*4.2.4.3 Output Data*

| After step | Calculation | Expected price label |
|------------|-------------|----------------------|
| 2 | 15.60 (rush hour, no discount) | Price: 15.60 EUR |
| 3 | 15.60 × 0.95 = 14.82 | Price: 14.82 EUR |
| 4 | 15.60 × 0.95 × 0.90 = 13.338 → 13.34 | Price: 13.34 EUR |
| 6 | 15.60 × 0.95 × 0.66 = 9.7812 → 9.78 | Price: 9.78 EUR |

*4.2.4.4 Output Notification:* the price updates immediately after each change, without a button.

**4.2.5 Test Procedures:** as in 4.0. *Preparation:* check that Georgi's profile has the card
"Over 60s" (tab "Customer profile").

---

### 4.3 TC-03 – Round Trip Price and Return Date Check

**4.3.1 System Functions:**
- F2: the price of a round trip is the sum of both journeys, each with its own time rule;
- F1: return trains are listed;
- F3: the return date is checked.

**4.3.2 Test/Function Relationships:** verifies FR-1.2, FR-1.3, FR-2.7. Related: R-SC1 – R-CC4,
BVA-40 – BVA-43. Automated: `SystemTestCasesTest.tc03RoundTrip`.

**4.3.3 Means of Control:** manual and automated.

**4.3.4 Test Data**

*4.3.4.1 Input Data*:
- customer Georgi ("over 60s");
- outbound IC103 12:00 (saver); return IC104 18:05 (rush hour);
- dates: travel date in 5 days, return date in 4 days (invalid).

*4.3.4.2 Input Commands*
1. Choose customer **georgi@example.com**.
2. Search **Plovdiv** from `09:00`, and select **IC103**.
3. Click **Round trip**, then select **IC104** in "Return trains".
4. Set "Travel date" to today + 5 days and "Return date" to today + 4 days (format `yyyy-MM-dd`), and click **Book**.

*4.3.4.3 Output Data*:
- after step 3, "Return trains" lists IC102 (09:40) and IC104 (18:05);
- the price is **Price: 20.08 EUR**, calculated as 15.60 × 0.95 × 0.66 = 9.78, plus 15.60 × 0.66 = 10.30.

*4.3.4.4 Output Notification:* after step 4, the status line says **"Return date cannot be before the
outbound date"**. No reservation is created.

**4.3.5 Test Procedures:** as in 4.0.

---

### 4.4 TC-04 – Book a Ticket

**4.4.1 System Functions:**
- F3: booking with a seat check, booking reference and confirmation;
- F2: the booked price.

**4.4.2 Test/Function Relationships:** verifies FR-3.3, FR-3.7, FR-3.8, FR-3.10 and NFR-14 (at most
5 screens). Related: B-SC1 – B-CC4, BVA-35, BVA-36. Automated: `SystemTestCasesTest.tc04Book`.

**4.4.3 Means of Control:** manual and automated.

**4.4.4 Test Data**

*4.4.4.1 Input Data*:
- customer Maria;
- IC103: 24 free seats before the test;
- R105: 0 free seats;
- travel date: the default (tomorrow).

*4.4.4.2 Input Commands*
1. Search **Plovdiv** from `09:00`.
2. Select **IC103** and click **Book**.
3. Select **R105** and click **Book**.

*4.4.4.3 Output Data*:
- after step 2, the "Free seats" of IC103 drops from **24 to 23**;
- the tab "My reservations" lists the new reservation RT-000003.

Booking takes 4 user actions on one screen (choose destination, Search, select train, Book), which
meets NFR-14.

*4.4.4.4 Output Notification*:
- step 2: **"Booking RT-000003 confirmed. Total: 14.82 EUR"**;
- step 3: **"No free seat on the selected train"**, and the seats of R105 stay 0.

**4.4.5 Test Procedures:** as in 4.0. *Termination:* also check the new reservation in "My reservations".

---

### 4.5 TC-05 – Add, Edit and View a Customer Profile

**4.5.1 System Functions:** F4 register, edit, view; unique e-mail; age rule for the "over 60s" card;
only one rail card.

**4.5.2 Test/Function Relationships:** verifies FR-5.1 – FR-5.6, FR-2.8, FR-2.9. Related:
ECP-13 – ECP-20, BVA-12 – BVA-17, ST2-*. Automated: `SystemTestCasesTest.tc05Profile`.

**4.5.3 Means of Control:** manual and automated.

**4.5.4 Test Data**

*4.5.4.1 Input Data*

| Step | Customer | Change | Class |
|------|----------|--------|-------|
| 2 | Maria | phone `+359 888 999 999` | valid edit |
| 3 | Maria | Register with her own e-mail | duplicate e-mail |
| 4 | Maria (34) | rail card "Over 60s" | age below 60 |
| 5 | new | `ivan@example.com`, name "Ivan Georgiev", no card | valid registration |
| 6 | Georgi | card "Over 60s" → "Family" | second rail card |

*4.5.4.2 Input Commands*
1. Open the tab **Customer profile**. Maria's data is shown (view).
2. Change "Phone" and click **Save changes**.
3. Click **Register as new customer**.
4. Choose rail card **Over 60s** and click **Save changes**.
5. Choose rail card **No rail card**, type e-mail `ivan@example.com` and name `Ivan Georgiev`, and click **Register as new customer**.
6. Choose customer **georgi@example.com** at the top, choose rail card **Family**, and click **Save changes**.

*4.5.4.3 Output Data*: after step 5, "Customer" at the top shows `ivan@example.com`. After steps 4 and
6, the stored card is unchanged: Maria has none, Georgi has "Over 60s".

*4.5.4.4 Output Notification:*

| Step | Expected message |
|------|------------------|
| 2 | Profile saved |
| 3 | E-mail already registered |
| 4 | Over 60s rail card requires age 60 or older |
| 5 | Customer registered |
| 6 | You can only hold one type of rail card |

**4.5.5 Test Procedures:** as in 4.0.

---

### 4.6 TC-06 – View Previous and Upcoming Reservations

**4.6.1 System Functions:** F5 list of all reservations of the customer from all booking channels,
filtered into upcoming and previous.

**4.6.2 Test/Function Relationships:** verifies FR-4.1. Related: ECP-31, ST1-T3 – T6. Automated:
`SystemTestCasesTest.tc06ViewReservations`.

**4.6.3 Means of Control:** manual and automated.

**4.6.4 Test Data**

*4.6.4.1 Input Data*: Maria's sample reservations, RT-000001 (web, active) and RT-000002 (ticket office, cancelled).

*4.6.4.2 Input Commands*
1. Open **My reservations**, with "Show: All".
2. Choose **Previous**.
3. Choose **Upcoming**.

*4.6.4.3 Output Data*

| After step | Rows shown |
|------------|------------|
| 1 | RT-000001 (WEB, 14.82, ACTIVE) and RT-000002 (TICKET_OFFICE, 41.80, CANCELLED) |
| 2 | only RT-000002 |
| 3 | only RT-000001 |

*4.6.4.4 Output Notification:* none. When RT-000002 is selected, "Change reservation" and "Cancel
reservation" are disabled (FR-4.7).

**4.6.5 Test Procedures:** as in 4.0.

---

### 4.7 TC-07 – Modify a Reservation

**4.7.1 System Functions:**
- F5: change of the train, with the price difference;
- F2: the new price;
- F3: the seat check for the new train.

**4.7.2 Test/Function Relationships:** verifies FR-4.2, FR-4.3. Related: DT2-R1 – R5, ST1-T2.
Automated: `SystemTestCasesTest.tc07Modify`.

**4.7.3 Means of Control:** manual and automated.

**4.7.4 Test Data**

*4.7.4.1 Input Data*: RT-000001 (IC103, 14.82 EUR). New train R105 (full), then IC101 07:10 (rush
hour, 15.60 EUR).

*4.7.4.2 Input Commands*
1. Open **My reservations**, choose **Upcoming**, and select RT-000001.
2. Choose train **R105 17:30** and click **Change reservation**.
3. Select RT-000001 again, choose **IC101 07:10**, and click **Change reservation**.

*4.7.4.3 Output Data:*
- after step 2, RT-000001 is unchanged: still IC103, 14.82;
- after step 3, RT-000001 shows IC101 and the price 15.60.

*4.7.4.4 Output Notification*:
- step 2: **"No free seat on the selected train"**;
- step 3: **"Changed RT-000001. Charge 0.78 EUR"**, because 15.60 − 14.82 = 0.78.

**4.7.5 Test Procedures:** as in 4.0.

---

### 4.8 TC-08 – Cancel a Reservation

**4.8.1 System Functions:** F5 cancellation with refund and release of the seat; no change of a
cancelled reservation.

**4.8.2 Test/Function Relationships:** verifies FR-4.4 – FR-4.7. Related: ST1-T3, ST1-N2, ST1-N3.
Automated: `SystemTestCasesTest.tc08Cancel`.

**4.8.3 Means of Control:** manual and automated.

**4.8.4 Test Data**

*4.8.4.1 Input Data*: RT-000002 (cancelled) and RT-000001 (active, 14.82 EUR).

*4.8.4.2 Input Commands*
1. Open **My reservations**, choose **Previous**, and select RT-000002.
2. Choose **Upcoming**, select RT-000001, and click **Cancel reservation**.
3. Choose **Previous**.

*4.8.4.3 Output Data*:
- after step 1, both buttons are disabled;
- after step 3, both reservations are listed as CANCELLED;
- in "Book tickets", IC103 again has 25 free seats after a new search.

*4.8.4.4 Output Notification:* step 2 shows **"Cancelled RT-000001. Refund 14.82 EUR by
&lt;today + 14 days&gt;"**.

**4.8.5 Test Procedures:** as in 4.0. *Constraint:* cancelling after departure is tested only
automatically (3.4).

---

### 4.9 TC-09 – Passenger Types and Promotions

**4.9.1 System Functions:** F6 promotion for a passenger type, shown in the price breakdown.

**4.9.2 Test/Function Relationships:** verifies FR-6.1 – FR-6.4, FR-2.12. Related: ECP-29, ECP-30,
BVA-23 – BVA-28. Automated: `SystemTestCasesTest.tc09PassengerTypes`.

**4.9.3 Means of Control:** manual and automated.

**4.9.4 Test Data**

*4.9.4.1 Input Data*: customer Maria, IC103 (14.82 EUR). Passenger types Senior 60+ (promotion 10 %)
and Adult (no promotion).

*4.9.4.2 Input Commands*
1. Search **Plovdiv** from `09:00`, and select **IC103**.
2. Choose passenger **Senior 60+**.
3. Choose passenger **Adult**.

*4.9.4.3 Output Data*

| After step | Expected price label |
|------------|----------------------|
| 2 | Price: 13.34 EUR (trip 14.82, promotion -1.48, coupon -0.00) |
| 3 | Price: 14.82 EUR |

The promotion is 14.82 × 10 % = 1.482, which rounds to 1.48.

*4.9.4.4 Output Notification:* none. The breakdown appears only when there is a discount.

**4.9.5 Test Procedures:** as in 4.0. *Preparation:* in "Promotions and coupons", check that
"Senior autumn offer" is active.

---

### 4.10 TC-10 – Discount Coupons

**4.10.1 System Functions:** F7 coupon check, deduction and single use; F3 booking with a coupon.

**4.10.2 Test/Function Relationships:** verifies FR-2.10, FR-2.11. Related: ECP-21 – ECP-25,
BVA-29 – BVA-34, DT3-R1 – R5. Automated: `SystemTestCasesTest.tc10Coupons`.

**4.10.3 Means of Control:** manual and automated.

**4.10.4 Test Data**

*4.10.4.1 Input Data*: customer Maria, IC103 (14.82 EUR), passenger Adult. Coupons `NOPE` (does not
exist) and `WELCOME5` (5.00 EUR, unused).

*4.10.4.2 Input Commands*
1. Search **Plovdiv** from `09:00`, and select **IC103**.
2. Type `NOPE` in "Coupon" and click **Apply**.
3. Type `WELCOME5`, click **Apply**, then click **Book**.
4. Select **IC103** again, type `WELCOME5`, and click **Apply**.

*4.10.4.3 Output Data*:
- after step 2, **Book** is disabled;
- after step 3, the price is **Price: 9.82 EUR (trip 14.82, promotion -0.00, coupon -5.00)**, and the booking is created;
- in "Promotions and coupons", WELCOME5 shows "Used: yes".

*4.10.4.4 Output Notification*:
- step 2: **"Coupon code is unknown"**;
- step 3: "Booking RT-000003 confirmed. Total: 9.82 EUR";
- step 4: **"Coupon has already been used"**.

**4.10.5 Test Procedures:** as in 4.0.

---

## 5.0 Test Results and Defects

### 5.1 Execution Record of 2026-11-28

Build 1.0-SNAPSHOT, macOS, Java 21.0.12.1, Maven 3.10.0.

| Test | Automated run | Manual run |
|------|---------------|------------|
| TC-01 | Passed | |
| TC-02 | Passed | |
| TC-03 | Passed | |
| TC-04 | Passed | |
| TC-05 | Passed | |
| TC-06 | Passed | |
| TC-07 | Passed | |
| TC-08 | Passed | |
| TC-09 | Passed | |
| TC-10 | Passed | |

The **manual run** column is filled in by the tester during the manual execution, using the steps in section 4.

**Summary of the full automated run** (`mvn test`): 311 tests, **311 passed**, 0 failed, 0 blocked,
0 not run. Every single test is listed in [lab07-test-report.md](lab07-test-report.md).

| Exit criterion (2.2) | Result |
|----------------------|--------|
| 1. All automated tests pass | Met: 311 / 311 |
| 2. TC-01 – TC-10 pass | Met by the automated run; manual run pending |
| 3. Domain coverage ≥ 90 % | Met: 100 % lines and branches |
| 4. No open Critical or Major defect | Met (section 5.2) |

### 5.2 Defect Log

All defects below were found during development, in the code reviews of Labs 3 to 5. They were
fixed before this test run. The test run itself found no new defects.

| ID | Title | Severity | Requirement | Found by | Status | Regression test |
|----|-------|----------|-------------|----------|--------|-----------------|
| DEF-01 | A same-day return train that departs before or with the outbound train was accepted | Major | FR-1.3 | Code review, Lab 5 | Fixed, verified | BVA-41, BVA-42, `TravelPlanTest` |
| DEF-02 | The booking confirmation disappeared because the price display was refreshed after it | Minor | FR-3.10 | Code review, Lab 5 | Fixed, verified | `PortalPanelTest`, TC-04 |
| DEF-03 | A search error message was cleared when a train was still selected | Minor | FR-1.13 | Code review, Lab 5 | Fixed | TC-01 (partly) |
| DEF-04 | The booking confirmation was a dialog box that automated tests could not reach | Minor (testability) | — | JaCoCo report, Lab 5 | Fixed: status line | `PortalPanelTest`, TC-04 |
| DEF-05 | Lab 3 document gave 15 / 15 instead of 14 / 14 covered lines for `TrainSearch` | Trivial | — | Re-measurement, Lab 5 | Fixed | — |

**By severity:**

| Severity | Count | Open |
|----------|-------|------|
| Critical | 0 | 0 |
| Major | 1 | 0 |
| Minor | 3 | 0 |
| Trivial | 1 | 0 |
