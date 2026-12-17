package softwaretesting.cfg;

import java.util.LinkedHashMap;
import java.util.SequencedMap;

/** The control flow graphs of the Lab 3 booking functions in package softwaretesting.railway.
 * They show the code as it was in Lab 3, before the refactoring of Lab 5.
 */
public final class RailwayGraphs {

    private RailwayGraphs() {}

    /** Graphs keyed by the file name suffix used in visualizations/lab03-cfg-*.svg. */
    public static SequencedMap<String, ControlFlowGraph> all() {
        SequencedMap<String, ControlFlowGraph> graphs = new LinkedHashMap<>();
        graphs.put("search", search());
        graphs.put("leg-price", legPrice());
        graphs.put("trip-price", tripPrice());
        graphs.put("book", book());
        return graphs;
    }

    public static ControlFlowGraph search() {
        return ControlFlowGraph.builder("TrainSearch.search(destination, earliestDeparture)")
                .decision(1, 0, 1, "if (destination == null || destination.isBlank())")
                .exit(2, 1, 2, "throw new IllegalArgumentException(\"Destination is required\")")
                .statement(3, 1, 1, "result = new ArrayList<>()")
                .decision(4, 2, 1, "for (Train train : timetable)  // next train?")
                .decision(5, 3, 1, "if (destination matches && !departure.isBefore(earliest))")
                .statement(6, 4, 1, "result.add(train)")
                .exit(7, 3, 0, "result.sort(by departure); return result")
                .edge(1, 2, "T").edge(1, 3, "F")
                .edge(3, 4)
                .edge(4, 5, "T").edge(4, 7, "F")
                .edge(5, 6, "T").edge(5, 4, "F")
                .edge(6, 4)
                .build();
    }

    public static ControlFlowGraph legPrice() {
        return ControlFlowGraph.builder("PriceCalculator.legPrice(train, railCard, withChild)")
                .statement(1, 0, 0, "price = baseFare(train); time = train.departure()")
                .decision(2, 1, 0, "if ((time >= 09:30 && time <= 16:00) || time > 19:30)")
                .statement(3, 2, 1, "price = price * 0.95   // saver")
                .decision(4, 3, 0, "if (railCard == OVER_60S)")
                .statement(5, 4, 1, "price = price * 0.66")
                .decision(6, 5, 0, "if (withChild && railCard == FAMILY)")
                .statement(7, 6, 1, "price = price * 0.50")
                .decision(8, 6, 0, "else if (withChild)")
                .statement(9, 7, 0, "price = price * 0.90")
                .exit(10, 8, 0, "return price rounded half-up to 0.01")
                .edge(1, 2)
                .edge(2, 3, "T").edge(2, 4, "F")
                .edge(3, 4)
                .edge(4, 5, "T").edge(4, 6, "F")
                .edge(5, 6)
                .edge(6, 7, "T").edge(6, 8, "F")
                .edge(7, 10)
                .edge(8, 9, "T").edge(8, 10, "F")
                .edge(9, 10)
                .build();
    }

    public static ControlFlowGraph tripPrice() {
        return ControlFlowGraph.builder("PriceCalculator.tripPrice(request)")
                .statement(1, 0, 0, "total = legPrice(outbound, railCard, withChild)")
                .decision(2, 1, 0, "if (tripType == ROUND_TRIP)")
                .decision(3, 2, 1, "if (inbound == null || inbound.origin != outbound.destination)")
                .exit(4, 3, 2, "throw new IllegalArgumentException(...)")
                .statement(5, 3, 1, "total = total + legPrice(inbound, railCard, withChild)")
                .exit(6, 4, 0, "return total")
                .edge(1, 2)
                .edge(2, 3, "T").edge(2, 6, "F")
                .edge(3, 4, "T").edge(3, 5, "F")
                .edge(5, 6)
                .build();
    }

    public static ControlFlowGraph book() {
        return ControlFlowGraph.builder("BookingService.book(request)")
                .statement(1, 0, 0, "price = tripPrice(request); roundTrip = (tripType == ROUND_TRIP)")
                .decision(2, 1, 0, "if (freeSeats(outbound) < 1 || roundTrip && freeSeats(inbound) < 1)")
                .exit(3, 2, 1, "throw new BookingException(\"No free seat ...\")")
                .statement(4, 2, 0, "takeSeat(outbound)")
                .decision(5, 3, 0, "if (roundTrip)")
                .statement(6, 4, 1, "takeSeat(inbound)")
                .exit(7, 5, 0, "booking = new Booking(...); bookings.add(booking); return booking")
                .edge(1, 2)
                .edge(2, 3, "T").edge(2, 4, "F")
                .edge(4, 5)
                .edge(5, 6, "T").edge(5, 7, "F")
                .edge(6, 7)
                .build();
    }
}
