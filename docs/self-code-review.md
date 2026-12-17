# Self Code Review

A review of my own code in `src/main/java/softwaretesting/railway` and the tests in `src/test/java`.
I reviewed the code against a checklist and used tool results (JaCoCo coverage, per-method
complexity, a manual mutation check) to find weak spots.

## 1. Checklist

| Area | Question | Result |
|------|----------|--------|
| Correctness | Do the pricing rules match the requirements (FR-2.1 – FR-2.7)? | Yes, verified by the decision table DT-1 (12 rules) and the Lab 3 test cases. One rounding deviation: see O-1. |
| Boundaries | Are `<` and `<=` correct at every limit? | Yes: departure times, age 60, dates, percentages, coupon values, seats and departure moments are tested on and around each limit (BVA-01 – BVA-43). |
| Error handling | Does every invalid input give a clear message and leave the data unchanged? | Yes for the services. "Check first, change after" in `book`, `cancel` and `changeSeats`. |
| Naming | Do names say what the code does? | Mostly. One exception: see O-5. |
| Duplication | Is logic repeated? | Removed in Lab 5: `BookingRequest.legs()`, `RowTableModel`, `Panels.DATE_FORMAT_MESSAGE`. |
| Complexity | Are methods short and simple? | Yes after Lab 5: the most complex method has V(G) = 6 (JaCoCo). `legPrice` went from 8 to 3. |
| Testability | Can every rule be tested without a window and without waiting? | Yes: the clock is injected (`Clock`), the GUI only calls services, `PriceCalculator` can be mocked. |
| Security and privacy | Can a customer reach another customer's data? | No for reservations ("Reservation not found", tested). There is no log-in: see O-4. |
| Tests | Do the tests notice defects, not just run the code? | Yes: 15 of 15 deliberately inserted defects were caught. One gap was found and closed: see F-7. |

## 2. Findings that were fixed

| ID | Finding | Where | Fix |
|----|---------|-------|-----|
| F-1 | A same-day return train that departs before or with the outbound train was accepted (DEF-01) | `TravelPlan` | New check, tested by BVA-41 and BVA-42 |
| F-2 | The booking confirmation disappeared because the price display was refreshed after it (DEF-02) | `BookingPanel.book` | Message is set last; tested by `PortalPanelTest` |
| F-3 | A search error message was cleared when a train was still selected (DEF-03) | `BookingPanel.search` | Message is set after the table refresh |
| F-4 | The booking confirmation was a dialog box that tests could not reach (DEF-04) | `BookingPanel` | Shown in the status line instead |
| F-5 | `legPrice`, `tripPrice` and `book` were too complex (V(G) 8, 4 and 6) | `PriceCalculator`, `BookingService` | Extract Method, Extract Class `SeatInventory` (Lab 5) |
| F-6 | Return-train search and route search lived in the GUI | `BookingPanel`, `ReservationsPanel` | Moved to `TrainSearch.returnTrains` and `trainsBetween` |
| F-7 | Test gap: when a cancel was rejected after departure, no test checked that the seat stayed taken. Swapping the check and the seat release in `cancel` went unnoticed | `FunctionalBvaTest` (BVA-37 – BVA-39) | The test now checks the free seats in both outcomes |
| F-8 | After the Lab 5 refactoring, the Lab 3 statement-coverage tests alone no longer run the new line `return BigDecimal.ONE` in `childFactor` (both are with a child) | `PriceCalculatorWhiteBoxTest` | Documented. The decision and condition coverage sets and the full suite cover it (100 %) |

## 3. Open findings

These are known and accepted for this version. None of them gives a wrong price in the tested
scenarios.

| ID | Finding | Where | Impact | Possible fix |
|----|---------|-------|--------|--------------|
| O-1 | A round trip is rounded per journey and then added. FR-2.7 says "round the final price" | `PriceCalculator.tripPrice` | The total can differ by 0.01 EUR from rounding once | Round only in `tripPrice`, or change FR-2.7 to "per journey" |
| O-2 | Seats are counted per train number, not per train and date | `SeatInventory` | A booking on one date uses a seat on every date | Key the seats by train and date |
| O-3 | `BookingService.bookings()` only grows; cancelled or changed reservations stay in it unchanged | `BookingService` | Only tests read the list, the GUI does not | Remove the list or keep it in step with `ReservationService` |
| O-4 | No log-in and no roles; the promotions tab is open to everyone | GUI | Anyone at the computer can act as any customer | Log-in with roles (NFR-8, NFR-10) |
| O-5 | Coupon and promotion errors are thrown as `BookingException` | `DiscountService` | The name does not match the cause | A separate `DiscountException` |
| O-6 | The default dates in the GUI use the system date, not the injected clock | `BookingPanel`, `PromotionsPanel` | Not testable with a fixed clock | Pass the clock to the panels |
| O-7 | `Train.toString()` is written for the GUI lists | `Train` | Display text sits in a domain class | A list renderer in the GUI |
| O-8 | GUI branches for some error messages and empty selections are not tested | `gui` package | 82 % lines, 65 % branches (whole package) | More `PortalPanelTest` cases |
| O-9 | A train has no arrival time, so the journey duration is unknown. A same-day return train only has to depart later than the outbound train, not after it arrives | `Train`, `TravelPlan` | A return train that departs while the passenger is still travelling is accepted (for example out 08:00, back 08:01). FR-1.9 (arrival time, duration) is only partly met | Add an arrival time to `Train`; require the return to depart after the outbound arrival; test the boundary with BVA |

## 4. Measurements

| Measure | Value |
|---------|-------|
| Tests | 311, all passing |
| Coverage of `softwaretesting.railway` (JaCoCo) | 100 % lines, 100 % branches |
| Coverage of the GUI package | 82 % lines, 65 % branches; without the launcher `BookingApp` and the screenshot tool: 92 % lines, 74 % branches |
| Most complex method after Lab 5 | V(G) = 6 (`TrainSearch.search`, `Promotion.appliesTo`, `DiscountService.validCoupon`) |
| Mutation spot check | 15 of 15 inserted defects detected |
