import java.time.Instant;
import java.util.*;

/**
 * LLD QUESTION 5: MOVIE TICKET BOOKING
 * Java 17+. Compile: javac MovieTicketBooking.java | Run: java MovieTicketBooking
 * Demonstrates shows, seats, temporary holds, expiry, payment confirmation,
 * and the rule that a seat can be confirmed only once per show.
 */
public class MovieTicketBooking {
    private static String requireText(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Value cannot be blank");
        return value;
    }

    enum BookingStatus { HELD, CONFIRMED, EXPIRED, CANCELLED }

    static final class Movie {
        final String id, title, language;
        Movie(String id, String title, String language) {
            this.id = requireText(id); this.title = requireText(title); this.language = requireText(language);
        }
    }

    static final class Seat {
        final String id, row;
        final int number;
        Seat(String id, String row, int number) {
            this.id = requireText(id); this.row = requireText(row);
            if (number <= 0) throw new IllegalArgumentException("Seat number must be positive");
            this.number = number;
        }
    }

    static final class Show {
        final String id;
        final Movie movie;
        final String theatreName;
        final Instant startsAt;
        private final Map<String, Seat> seats = new LinkedHashMap<>();
        Show(String id, Movie movie, String theatreName, Instant startsAt) {
            this.id = requireText(id); this.movie = Objects.requireNonNull(movie);
            this.theatreName = requireText(theatreName); this.startsAt = Objects.requireNonNull(startsAt);
        }
        void addSeat(Seat seat) {
            if (seats.putIfAbsent(seat.id, seat) != null) throw new IllegalArgumentException("Duplicate seat");
        }
        boolean hasSeat(String seatId) { return seats.containsKey(seatId); }
        Collection<Seat> getSeats() { return Collections.unmodifiableCollection(seats.values()); }
    }

    static final class Booking {
        final String id = UUID.randomUUID().toString();
        final String customerId, showId;
        final List<String> seatIds;
        final Instant expiresAt;
        BookingStatus status = BookingStatus.HELD;
        String paymentReference;
        Booking(String customerId, String showId, List<String> seatIds, Instant expiresAt) {
            this.customerId = customerId; this.showId = showId;
            this.seatIds = List.copyOf(seatIds); this.expiresAt = expiresAt;
        }
    }

    interface PaymentGateway {
        /** Implementations should make paymentReference/idempotencyKey safe to retry. */
        boolean capture(String paymentReference, long amountPaise);
    }

    static final class DemoPaymentGateway implements PaymentGateway {
        public boolean capture(String paymentReference, long amountPaise) {
            System.out.println("Captured ₹" + amountPaise / 100.0 + " using " + paymentReference);
            return true;
        }
    }

    static final class BookingService {
        private final Map<String, Show> shows = new HashMap<>();
        private final Map<String, Booking> bookings = new HashMap<>();
        // showId:seatId -> active hold booking ID
        private final Map<String, String> holds = new HashMap<>();
        private final Map<String, Set<String>> confirmedSeats = new HashMap<>();
        private final long holdDurationSeconds;
        private final long pricePerSeatPaise;
        private final PaymentGateway paymentGateway;

        BookingService(long holdDurationSeconds, long pricePerSeatPaise, PaymentGateway paymentGateway) {
            if (holdDurationSeconds <= 0 || pricePerSeatPaise < 0) throw new IllegalArgumentException();
            this.holdDurationSeconds = holdDurationSeconds;
            this.pricePerSeatPaise = pricePerSeatPaise;
            this.paymentGateway = Objects.requireNonNull(paymentGateway);
        }

        void addShow(Show show) {
            if (shows.putIfAbsent(show.id, show) != null) throw new IllegalArgumentException("Show already exists");
        }

        /** In production this operation becomes a transaction with row locks or atomic seat updates. */
        synchronized Booking holdSeats(String customerId, String showId, List<String> requestedSeatIds) {
            if (customerId == null || customerId.isBlank()) throw new IllegalArgumentException("Customer ID required");
            Show show = require(shows, showId, "Show not found");
            expireOldHolds();
            if (requestedSeatIds == null || requestedSeatIds.isEmpty()) throw new IllegalArgumentException("Select seats");
            if (new HashSet<>(requestedSeatIds).size() != requestedSeatIds.size())
                throw new IllegalArgumentException("Duplicate seat selected");

            Set<String> booked = confirmedSeats.getOrDefault(showId, Set.of());
            for (String seatId : requestedSeatIds) {
                if (!show.hasSeat(seatId)) throw new IllegalArgumentException("Seat does not exist: " + seatId);
                String key = seatKey(showId, seatId);
                if (booked.contains(seatId) || holds.containsKey(key))
                    throw new IllegalStateException("Seat is not available: " + seatId);
            }

            Booking booking = new Booking(customerId, showId, requestedSeatIds,
                    Instant.now().plusSeconds(holdDurationSeconds));
            for (String seatId : requestedSeatIds) holds.put(seatKey(showId, seatId), booking.id);
            bookings.put(booking.id, booking);
            return booking;
        }

        synchronized void confirmBooking(String bookingId, String paymentReference) {
            Booking booking = require(bookings, bookingId, "Booking not found");
            expireOldHolds();
            if (booking.status != BookingStatus.HELD) throw new IllegalStateException("Booking is not held");
            if (paymentReference == null || paymentReference.isBlank())
                throw new IllegalArgumentException("Payment reference required");

            for (String seatId : booking.seatIds) {
                if (!booking.id.equals(holds.get(seatKey(booking.showId, seatId))))
                    throw new IllegalStateException("Seat hold has expired or been lost");
            }

            long amount = Math.multiplyExact(pricePerSeatPaise, booking.seatIds.size());
            if (!paymentGateway.capture(paymentReference, amount))
                throw new IllegalStateException("Payment was not successful");

            confirmedSeats.computeIfAbsent(booking.showId, ignored -> new HashSet<>()).addAll(booking.seatIds);
            booking.seatIds.forEach(id -> holds.remove(seatKey(booking.showId, id)));
            booking.paymentReference = paymentReference;
            booking.status = BookingStatus.CONFIRMED;
        }

        synchronized void cancelHeldBooking(String bookingId) {
            Booking booking = require(bookings, bookingId, "Booking not found");
            if (booking.status != BookingStatus.HELD) throw new IllegalStateException("Only a held booking can be cancelled here");
            booking.seatIds.forEach(id -> holds.remove(seatKey(booking.showId, id), booking.id));
            booking.status = BookingStatus.CANCELLED;
        }

        private void expireOldHolds() {
            Instant now = Instant.now();
            for (Booking booking : bookings.values()) {
                if (booking.status == BookingStatus.HELD && !booking.expiresAt.isAfter(now)) {
                    booking.seatIds.forEach(id -> holds.remove(seatKey(booking.showId, id), booking.id));
                    booking.status = BookingStatus.EXPIRED;
                }
            }
        }

        private static String seatKey(String showId, String seatId) { return showId + ":" + seatId; }
        private static String requireText(String value) {
            if (value == null || value.isBlank()) throw new IllegalArgumentException("Value cannot be blank");
            return value;
        }
        private static <K, V> V require(Map<K, V> map, K key, String message) {
            V value = map.get(key);
            if (value == null) throw new NoSuchElementException(message);
            return value;
        }
    }

    public static void main(String[] args) {
        Movie movie = new Movie("MOV-1", "Example Film", "English");
        Show show = new Show("SHOW-1", movie, "Central Theatre", Instant.now().plusSeconds(3600));
        show.addSeat(new Seat("A1", "A", 1));
        show.addSeat(new Seat("A2", "A", 2));

        BookingService service = new BookingService(300, 25000, new DemoPaymentGateway());
        service.addShow(show);
        Booking booking = service.holdSeats("CUSTOMER-1", "SHOW-1", List.of("A1", "A2"));
        System.out.println("Held booking: " + booking.id + " expires at " + booking.expiresAt);
        service.confirmBooking(booking.id, "PAYMENT-REF-100");
        System.out.println("Final booking status: " + booking.status);
    }
}
