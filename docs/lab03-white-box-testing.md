# Lab 3 — Structure-Based (White-box) Testing

> The code, CFGs and coverage figures in this document show the state at the end of Lab 3. Lab 5 refactored
> these functions without changing their behaviour: see [lab05-refactoring.md](lab05-refactoring.md). The Lab 3
> test cases still run unchanged against the refactored code.

## 1. Implementation

The booking process is implemented in package `softwaretesting.railway` according to the
requirements v2 ([lab02-requirements-v2.md](lab02-requirements-v2.md)).

| Module from the lab | Class / method | Requirements |
|---------------------|----------------|--------------|
| Search trains by destination and time | `TrainSearch.search(destination, earliestDeparture)` | FR-1.1 |
| Price according to one-way or round trip | `PriceCalculator.tripPrice(request)` | FR-1.2, FR-1.3 |
| Price according to dynamic pricing rules | `PriceCalculator.legPrice(train, railCard, withChild)` | FR-2.1 – FR-2.7 |
| Book tickets | `BookingService.book(request)` | FR-3.3, FR-3.7, FR-3.8 |
| GUI | `gui.BookingPanel`, started by `gui.BookingApp` (Swing) | — |

Pricing constants: rate 0.10 EUR/km; saver 5 % for departures 09:30–16:00 and 19:31–23:59;
"over 60s" card 34 %; family card with a child 50 %; child without family card 10 %.
Discounts are multiplied in this order, and the result is rounded half-up to 0.01 EUR (FR-2.7).

![Booking GUI: round trip Sofia – Plovdiv with an "over 60s" rail card](../visualizations/lab03-booking-gui.png)

*Round trip IC103 (12:00, saver) + IC104 (18:05, rush hour), "over 60s" card:
15.60 × 0.95 × 0.66 = 9.78 and 15.60 × 0.66 = 10.30, total 20.08 EUR.*

Run the GUI: `mvn -q compile && java -cp target/classes softwaretesting.railway.gui.BookingApp`

## 2. Coverage criteria

| Criterion | Every … must be executed at least once |
|-----------|-----------------------------------------|
| **Statement coverage (SC)** | statement (node of the CFG) |
| **Decision coverage (DC)** | outcome (true and false) of every decision (edge leaving a decision node) |
| **Condition coverage (CC)** | outcome (true and false) of every atomic condition inside a decision |

DC includes SC. CC does **not** include DC in general. For `if (A || B)`, the tests
(A=T, B=F) and (A=F, B=T) give full CC, but the decision is true both times. The CC test sets
below are chosen so that they also reach full DC.

Java evaluates `&&` and `||` with short-circuit evaluation. A condition that is not evaluated
is marked "–" and does not count. The test data makes sure every condition is **actually
evaluated** as both true and false.

Cyclomatic complexity V(G) = E − N + 2. All exit nodes (return, throw) are joined into one
end node first. For binary decisions this equals *decisions + 1*. V(G) is the number of
independent paths and an upper bound for the DC test set.

The CFGs are generated from Java (`softwaretesting.cfg.RailwayGraphs`). Their structure
(T/F branches, reachability, V(G)) is checked by `RailwayGraphsTest`.

## 3. `TrainSearch.search(destination, earliestDeparture)`

```java
 1  if (destination == null || destination.isBlank())                 // D1: C1 || C2
 2      throw new IllegalArgumentException("Destination is required");
 3  List<Train> result = new ArrayList<>();
 4  for (Train train : timetable)                                       // D4: next train?
 5      if (train.destination().equalsIgnoreCase(destination)
            && !train.departure().isBefore(earliestDeparture))          // D5: C3 && C4
 6          result.add(train);
 7  result.sort(by departure); return result;
```

![CFG of search](../visualizations/lab03-cfg-search.svg)

V(G) = 3 decisions + 1 = **4**.

**Conditions.** C1 `destination == null` · C2 `destination.isBlank()` ·
C3 destination of the train matches · C4 train departs at or later than `earliestDeparture`.

**Test timetable** (in this order): IC101 Sofia→Plovdiv 07:10 · IC103 Sofia→Plovdiv 12:00 ·
IC201 Sofia→Burgas 06:45.

| Set | ID | destination | earliest | Expected | Path / outcomes |
|-----|----|-------------|----------|----------|-----------------|
| SC | S-SC1 | `""` | 08:00 | IllegalArgumentException | 1 → 2 |
| SC | S-SC2 | `"Plovdiv"` | 08:00 | [IC103] | 1 → 3 → 4 → 5 → 4 → 5 → 6 → 4 → 5 → 4 → 7 |
| DC | S-DC1 | `""` | 08:00 | IllegalArgumentException | D1 = T |
| DC | S-DC2 | `"Plovdiv"` | 08:00 | [IC103] | D1 = F; D4 = T, F; D5 = T (IC103), F (IC101, IC201) |
| CC | S-CC1 | `null` | 08:00 | IllegalArgumentException | C1 = T, C2 = – |
| CC | S-CC2 | `"   "` | 08:00 | IllegalArgumentException | C1 = F, C2 = T |
| CC | S-CC3 | `"plovdiv"` | 08:00 | [IC103] | C1 = F, C2 = F; IC103: C3 = T, C4 = T; IC101: C3 = T, C4 = F; IC201: C3 = F, C4 = – |

## 4. `PriceCalculator.legPrice(train, railCard, withChild)`

```java
 1  BigDecimal price = baseFare(train); LocalTime time = train.departure();
 2  if ((!time.isBefore(09:30) && !time.isAfter(16:00)) || time.isAfter(19:30))   // D2: (A && B) || C
 3      price = price * 0.95;
 4  if (railCard == OVER_60S)                                                       // D4: F
 5      price = price * 0.66;
 6  if (withChild && railCard == FAMILY)                                            // D6: D && E
 7      price = price * 0.50;
 8  else if (withChild)                                                             // D8: G
 9      price = price * 0.90;
10  return price.setScale(2, HALF_UP);
```

![CFG of legPrice](../visualizations/lab03-cfg-leg-price.svg)

V(G) = 4 decisions + 1 = **5**.

**Conditions.** A `time ≥ 09:30` · B `time ≤ 16:00` · C `time > 19:30` ·
F `railCard == OVER_60S` · D `withChild` (in D6) · E `railCard == FAMILY` · G `withChild` (in D8).

All test trains are 200 km long, so the base fare is **20.00 EUR**.

| Set | ID | departure | railCard | withChild | Expected (EUR) | Path / outcomes |
|-----|----|-----------|----------|-----------|----------------|-----------------|
| SC | P-SC1 | 10:00 | OVER_60S | true | 11.29 | 1 → 2 → 3 → 4 → 5 → 6 → 8 → 9 → 10 |
| SC | P-SC2 | 10:00 | FAMILY | true | 9.50 | 1 → 2 → 3 → 4 → 6 → 7 → 10 |
| DC | P-DC1 | 10:00 | OVER_60S | true | 11.29 | D2 = T, D4 = T, D6 = F, D8 = T |
| DC | P-DC2 | 08:00 | FAMILY | true | 10.00 | D2 = F, D4 = F, D6 = T |
| DC | P-DC3 | 08:00 | NONE | false | 20.00 | D2 = F, D4 = F, D6 = F, D8 = F |
| CC | P-CC1 | 08:00 | NONE | false | 20.00 | A = F, B = –, C = F; F = F; D = F, E = –; G = F |
| CC | P-CC2 | 12:00 | FAMILY | true | 9.50 | A = T, B = T, C = –; F = F; D = T, E = T; G = – |
| CC | P-CC3 | 20:00 | OVER_60S | true | 11.29 | A = T, B = F, C = T; F = T; D = T, E = F; G = T |

Calculation of P-SC1: 20.00 × 0.95 = 19.00; × 0.66 = 12.54; × 0.90 = 11.286 → **11.29**.

Each condition is true in at least one CC test and false in at least one:
A (CC2/CC1), B (CC2/CC3), C (CC3/CC1), D (CC2/CC1), E (CC2/CC3), F (CC3/CC1), G (CC3/CC1).
The same tests also give DC: D2 T/F (CC2/CC1), D4 T/F (CC3/CC1), D6 T/F (CC2/CC1), D8 T/F (CC3/CC1).

As extra black-box checks, the boundary times 09:29, 09:30, 16:00, 16:01, 19:30, 19:31, 00:00
and 23:59 are also tested. White-box tests alone do not catch an off-by-one boundary.

## 5. `PriceCalculator.tripPrice(request)`

```java
 1  BigDecimal total = legPrice(outbound, railCard, withChild);
 2  if (tripType == ROUND_TRIP)                                                    // D2: R
 3      if (inbound == null || !inbound.origin().equals(outbound.destination()))   // D3: N || M
 4          throw new IllegalArgumentException("A round trip needs a return train from ...");
 5      total = total + legPrice(inbound, railCard, withChild);
 6  return total;
```

![CFG of tripPrice](../visualizations/lab03-cfg-trip-price.svg)

V(G) = 2 decisions + 1 = **3**.

**Conditions.** R `tripType == ROUND_TRIP` · N `inbound == null` ·
M return train does not start at the outbound destination.

**Test data.** Outbound Sofia→Plovdiv 08:00, 200 km (20.00) · valid return Plovdiv→Sofia 10:00,
200 km (saver, 19.00) · wrong return Burgas→Sofia 10:00. No rail card, no child.

| Set | ID | Trip | Return train | Expected | Path / outcomes |
|-----|----|------|--------------|----------|-----------------|
| SC | R-SC1 | round trip | Plovdiv→Sofia | 39.00 | 1 → 2 → 3 → 5 → 6 |
| SC | R-SC2 | round trip | none | IllegalArgumentException | 1 → 2 → 3 → 4 |
| DC | R-DC1 | one-way | — | 20.00 | D2 = F |
| DC | R-DC2 | round trip | Plovdiv→Sofia | 39.00 | D2 = T, D3 = F |
| DC | R-DC3 | round trip | none | IllegalArgumentException | D2 = T, D3 = T |
| CC | R-CC1 | one-way | — | 20.00 | R = F |
| CC | R-CC2 | round trip | none | IllegalArgumentException | R = T; N = T, M = – |
| CC | R-CC3 | round trip | Burgas→Sofia | IllegalArgumentException | R = T; N = F, M = T |
| CC | R-CC4 | round trip | Plovdiv→Sofia | 39.00 | R = T; N = F, M = F |

## 6. `BookingService.book(request)`

```java
 1  BigDecimal price = calculator.tripPrice(request); boolean roundTrip = tripType == ROUND_TRIP;
 2  if (freeSeats(outbound) < 1 || roundTrip && freeSeats(inbound) < 1)             // D2: X || (Y && Z)
 3      throw new BookingException("No free seat on the selected train");
 4  takeSeat(outbound);
 5  if (roundTrip)                                                                   // D5: Y
 6      takeSeat(inbound);
 7  Booking booking = new Booking(nextReference, request, price); bookings.add(booking); return booking;
```

![CFG of book](../visualizations/lab03-cfg-book.svg)

V(G) = 2 decisions + 1 = **3**.

**Conditions.** X outbound train has no free seat · Y `roundTrip` · Z return train has no free seat.

**Test data.** Free seats: OUT-FREE 5, OUT-FULL 0 (Sofia→Plovdiv 08:00) and BACK-FREE 3,
BACK-FULL 0 (Plovdiv→Sofia 10:00). All trains are 200 km; no rail card, no child.

| Set | ID | Trip | Trains | Expected | Path / outcomes |
|-----|----|------|--------|----------|-----------------|
| SC | B-SC1 | one-way | OUT-FULL | BookingException | 1 → 2 → 3 |
| SC | B-SC2 | round trip | OUT-FREE + BACK-FREE | RT-000001, 39.00; seats 4 and 2 | 1 → 2 → 4 → 5 → 6 → 7 |
| DC | B-DC1 | one-way | OUT-FULL | BookingException | D2 = T |
| DC | B-DC2 | one-way | OUT-FREE | seats 4 and 3 | D2 = F, D5 = F |
| DC | B-DC3 | round trip | OUT-FREE + BACK-FREE | seats 4 and 2 | D2 = F, D5 = T |
| CC | B-CC1 | one-way | OUT-FULL | BookingException | X = T, Y = –, Z = – |
| CC | B-CC2 | one-way | OUT-FREE | 20.00 | X = F, Y = F, Z = – |
| CC | B-CC3 | round trip | OUT-FREE + BACK-FULL | BookingException; OUT-FREE still 5 seats | X = F, Y = T, Z = T |
| CC | B-CC4 | round trip | OUT-FREE + BACK-FREE | 39.00 | X = F, Y = T, Z = F |

## 7. Summary and measured coverage

| Function | V(G) | SC tests | DC tests | CC tests |
|----------|------|----------|----------|----------|
| `search` | 4 | 2 | 2 | 3 |
| `legPrice` | 5 | 2 | 3 | 3 |
| `tripPrice` | 3 | 2 | 3 | 4 |
| `book` | 3 | 2 | 3 | 4 |

The tests are in `src/test/java/softwaretesting/railway/*WhiteBoxTest.java`. Each test set is a
`@Nested` class (`StatementCoverage`, `DecisionCoverage`, `ConditionCoverage`), and the test case
IDs match the tables above. `mvn test` runs them with JaCoCo. The report is in
`target/site/jacoco/index.html`.

| Class | Line coverage | Branch coverage |
|-------|---------------|-----------------|
| `TrainSearch` | 14 / 14 (100 %) | 10 / 10 (100 %) |
| `PriceCalculator` | 29 / 29 (100 %) | 20 / 20 (100 %) |
| `BookingService` | 20 / 20 (100 %) | 10 / 10 (100 %) |

JaCoCo counts a branch for every outcome of every atomic condition in the bytecode. Its branch
coverage is therefore closer to condition coverage than to decision coverage.
