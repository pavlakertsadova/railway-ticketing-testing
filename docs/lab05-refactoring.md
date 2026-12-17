# Lab 5 — Refactoring and New Functionality

The lab has three steps, done in this order:

1. Refactor the existing code, based on the unit tests of Lab 4.
2. Implement reservations, customer profiles, and passenger types with promotions and coupons.
3. Refactor again where the new code needs it.

Test results: [lab05-test-report.md](lab05-test-report.md) (generated).

## 1. Refactoring based on the unit tests

**Refactoring** changes the structure of code without changing its behaviour. The Lab 4 tests are the
safety net: they must pass, unchanged, after every refactoring.

**Evidence for step 1.** Before step 1, 101 tests passed. After step 1, 101 tests passed, and the SHA-256
checksums of `TrainSearchWhiteBoxTest`, `PriceCalculatorWhiteBoxTest` and `BookingServiceWhiteBoxTest` were
the same as before. All 33 Lab 3 test cases therefore ran unedited against the new code.

| # | Problem found | How it showed up | Refactoring | Result |
|---|---------------|------------------|-------------|--------|
| 1 | `legPrice` mixes the time rule, the card rule and the child rule | 3 CC tests were needed for one long condition | **Extract Method:** `isSaverTime`, `childFactor` | V(G) 8 → 3 |
| 2 | `tripPrice` validates and calculates in one method | Nested `if` in the R-CC tests | **Extract Method:** `requireValidReturnTrain` | V(G) 4 → 2 |
| 3 | Round trip logic repeated in `tripPrice` and `book` | The same outbound/inbound pair in the test data of both | **Move Method + loop:** `BookingRequest.legs()` | No repeated `if (roundTrip)` |
| 4 | `BookingService` both books and counts seats | Seat tests had to go through `book` | **Extract Class:** `SeatInventory` | V(G) of `book` 6 → 1; seats tested directly |
| 5 | Return train search lived in the GUI | Could only be tested through the GUI | **Move Method:** `TrainSearch.returnTrains` | Direct unit test |
| 6 | `book()` in the GUI was not tested at all | JaCoCo showed it red: `JOptionPane` cannot run without a window | **Replace dialog with status label** | Booking flow tested in `PortalPanelTest` |

Row 6 is a small visible change: the confirmation now appears in the status line instead of a pop-up dialog.

V(G) values are measured by JaCoCo per method. JaCoCo counts each atomic condition, so its numbers can be
higher than the decision-based values in Lab 3.

## 2. New functionality

```
gui.PortalPanel (tabs)
 ├── BookingPanel        ┐
 ├── ReservationsPanel   ├─► RailwayServices (connects all services)
 ├── ProfilePanel        │     ├── ReservationService ─► CustomerService
 └── PromotionsPanel     ┘     │                      ─► DiscountService
                               │                      ─► PriceCalculator
                               │                      ─► BookingService ─► SeatInventory
                               └── TrainSearch
```

Time comes from an injected `java.time.Clock`. Tests can therefore set "now" to one minute before a
departure, which is not possible with `LocalDateTime.now()`.

### Traceability to the requirements

| Function | Requirements (v2) | Code | Tests |
|----------|-------------------|------|-------|
| See previous reservations, all channels | FR-4.1 | `ReservationService.reservationsOf`, `previous`, `upcoming` | `ReservationServiceTest.See` |
| Create a reservation | FR-3.3, FR-3.7 | `ReservationService.create` | `ReservationServiceTest.Create` |
| Modify: train, date, passenger | FR-4.2, FR-4.3 | `ReservationService.change` | `ReservationServiceTest.Change` |
| Cancel, release seat, refund | FR-4.4, FR-4.5, FR-4.6 | `ReservationService.cancel` | `ReservationServiceTest.Cancel` |
| No change after departure | FR-4.7 | `ReservationService.canChange` | `ReservationServiceTest.Rules` |
| Only own reservations | NFR-9 | `ReservationService.find` | `ReservationServiceTest.Rules` |
| Add, edit, view profile | FR-5.1, FR-5.2, FR-5.3 | `CustomerService` | `CustomerServiceTest` |
| Profile rules | FR-5.4, FR-5.5, FR-5.6, FR-2.8, FR-2.9 | `CustomerService` | `CustomerServiceTest` |
| Passenger types | FR-6.1 | `PassengerType`, `BookingRequest.forPassenger` | `TravelPlanTest`, `DiscountServiceTest` |
| Promotions | FR-6.2, FR-6.3, FR-6.4 | `Promotion`, `DiscountService` | `DiscountServiceTest.Promotions` |
| Coupons | FR-2.10, FR-2.11 | `Coupon`, `DiscountService` | `DiscountServiceTest.Coupons` |
| Price breakdown | FR-2.12 | `PriceQuote`, `BookingPanel` | `PortalPanelTest` |

### Decisions the requirements leave open

These are proposals and should be confirmed with the product owner.

| # | Decision |
|---|----------|
| D-1 | A booking gets one promotion: the largest valid one for its passenger type. |
| D-2 | Order of discounts: trip price → promotion → coupon. The total is never below 0.00 EUR. |
| D-3 | A promotion or coupon counts as used only after a successful booking. A price preview uses nothing. |
| D-4 | Cancelling gives a full refund, due within 14 days. The used coupon and promotion use are not restored. |
| D-5 | After a change, the original promotion and coupon amount stays. It is not checked again. |
| D-6 | A reservation can change until its **first** train departs. It counts as previous from the departure of its **last** train, or when cancelled. |
| D-7 | A rail card discount needs that card in the customer's profile. |
| D-8 | A rail card cannot change directly into another one. The customer first removes the old card (FR-2.9). |
| D-9 | A same-day return train must depart later than the outbound train. |

### Known limitations

- **Deviation from FR-5.2:** the e-mail address cannot be edited, because it identifies the customer and links their reservations.
- **Seats** are counted per train number, not per train and date, so a booking on one date uses a seat on all dates.
- **No real payments:** charges and refunds are calculated and shown, but no money moves and no e-mail is sent.
- **No log-in or roles:** the customer is chosen from a list and the promotions tab is open to everyone. NFR-8 and NFR-10 are not implemented.
- **Senior passenger type** is not checked against the age of the customer, because a customer can book for someone else.
- **Data is kept in memory** and is lost when the application closes.
- **No shopping cart yet:** coupons apply to the single booking (FR-3.1 and FR-3.2 are still open).
- **The GUI** changes only the outbound train of a round trip. `ReservationService.change` accepts a complete new plan.

## 3. Refactoring of the new code

| # | Problem | Refactoring |
|---|---------|-------------|
| 1 | `CustomerService.validate` was the most complex method, V(G) 7 | **Extract Method:** `requireContactDetails`, `requireValidAge` (V(G) 1, 4, 4) |
| 2 | `DiscountService.quote` calculated both discounts inline, V(G) 5 | **Extract Method:** `promotionDiscount`, `couponDiscount` (V(G) 3, 2, 2) |
| 3 | The same `try/catch` in `ProfilePanel.save` and `register` | **Extract Method:** `run` |
| 4 | The same date message copied in four places | **Replace Magic Value with Constant:** `Panels.DATE_FORMAT_MESSAGE` |
| 5 | A separate table model class for every table would repeat code | **Generalize:** `RowTableModel<T>` replaces `TrainTableModel` |
| 6 | Route search logic in `ReservationsPanel` | **Move Method:** `TrainSearch.trainsBetween`, also used by `returnTrains` |
| 7 | Positions in a list (`trains.get(5)`) in `SampleData` | **Replace with named lookup:** `train("IC203")` |
| 8 | Fully qualified names and an outdated comment in test classes | **Clean-up** of test code |

## 4. Verification

| Check | Result |
|-------|--------|
| All tests (`mvn test`) | 196 of 196 pass (101 before this lab) |
| Lab 3 test cases | 33 of 33 pass |
| Coverage, package `softwaretesting.railway` (JaCoCo) | 408 / 408 lines, 176 / 176 branches |
| Coverage, GUI package | Partial: some error messages, empty selections and the start of the window are not covered |
| Manual mutation check | 15 of 15 deliberately inserted defects were caught |

**Mutation check.** 100 % coverage shows that code ran, not that a test would notice a defect. Each of these
defects was inserted on its own, the service tests were run, and the code was restored. At least one test
failed every time.

| # | Inserted defect | # | Inserted defect |
|---|-----------------|---|-----------------|
| M1 | Over 60s card needs age above 60 | M9 | Charge and refund swapped |
| M2 | Second rail card allowed | M10 | Another customer's reservation reachable |
| M3 | Expired promotion still applies | M11 | Departed train can change |
| M4 | Maximum uses off by one | M12 | Rail card not checked on create |
| M5 | Coupon can make the total negative | M13 | Failed change loses the old seat |
| M6 | Smallest promotion chosen | M14 | Same-time return train allowed |
| M7 | Coupon never marked as used | M15 | Family discount lost in `childFactor` |
| M8 | Cancelling keeps the seat | | |

The mutations were chosen by hand, so this is a spot check and not a full mutation test.

## 5. Screens

![Booking with passenger type, promotion and coupon](../visualizations/lab05-gui-booking.png)

![Reservations](../visualizations/lab05-gui-reservations.png)

![Customer profile](../visualizations/lab05-gui-profile.png)

![Promotions and coupons](../visualizations/lab05-gui-promotions.png)

## 6. Running

```bash
mvn test                                                                   # all tests + JaCoCo
mvn -q compile && java -cp target/classes softwaretesting.railway.gui.BookingApp   # the portal
java -cp target/classes softwaretesting.testreport.UnitTestReport          # regenerate the test report
java -Djava.awt.headless=true -cp target/classes softwaretesting.railway.gui.GuiScreenshot   # regenerate the screens
```
