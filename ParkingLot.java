import java.time.Duration;
import java.time.Instant;
import java.util.*;

/**
 * LLD QUESTION 2: PARKING LOT
 * Java 17+. Compile: javac ParkingLot.java | Run: java ParkingLot
 * A small in-memory design demonstrating composition, strategy interfaces,
 * ticket lifecycle, spot compatibility and synchronized entry/exit.
 */
public class ParkingLot {
    enum VehicleType { MOTORCYCLE, CAR, TRUCK }
    enum SpotType { MOTORCYCLE, COMPACT, LARGE }

    static final class Vehicle {
        final String registrationNumber;
        final VehicleType type;
        Vehicle(String registrationNumber, VehicleType type) {
            if (registrationNumber == null || registrationNumber.isBlank())
                throw new IllegalArgumentException("Registration number is required");
            this.registrationNumber = registrationNumber;
            this.type = Objects.requireNonNull(type);
        }
    }

    static final class ParkingSpot {
        final String id;
        final SpotType type;
        private Vehicle parkedVehicle;
        ParkingSpot(String id, SpotType type) {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("Spot ID required");
            this.id = id;
            this.type = Objects.requireNonNull(type);
        }
        boolean isFree() { return parkedVehicle == null; }
        boolean canFit(Vehicle vehicle) {
            return switch (vehicle.type) {
                case MOTORCYCLE -> true;
                case CAR -> type == SpotType.COMPACT || type == SpotType.LARGE;
                case TRUCK -> type == SpotType.LARGE;
            };
        }
        void park(Vehicle vehicle) {
            if (!isFree()) throw new IllegalStateException("Spot is occupied");
            if (!canFit(vehicle)) throw new IllegalArgumentException("Vehicle does not fit this spot");
            parkedVehicle = vehicle;
        }
        void vacate() {
            if (isFree()) throw new IllegalStateException("Spot is already empty");
            parkedVehicle = null;
        }
    }

    static final class ParkingFloor {
        final int floorNumber;
        private final List<ParkingSpot> spots = new ArrayList<>();
        ParkingFloor(int floorNumber) {
            if (floorNumber < 0) throw new IllegalArgumentException("Floor cannot be negative");
            this.floorNumber = floorNumber;
        }
        void addSpot(ParkingSpot spot) { spots.add(Objects.requireNonNull(spot)); }
        List<ParkingSpot> getSpots() { return Collections.unmodifiableList(spots); }
    }

    static final class ParkingLotModel {
        final String name;
        private final List<ParkingFloor> floors = new ArrayList<>();
        ParkingLotModel(String name) {
            if (name == null || name.isBlank()) throw new IllegalArgumentException("Lot name required");
            this.name = name;
        }
        void addFloor(ParkingFloor floor) { floors.add(Objects.requireNonNull(floor)); }
        List<ParkingFloor> getFloors() { return Collections.unmodifiableList(floors); }
    }

    interface ParkingStrategy {
        ParkingSpot findSpot(List<ParkingFloor> floors, Vehicle vehicle);
    }

    /** Selects the first compatible free spot. Another strategy can choose nearest/cheapest. */
    static final class FirstAvailableStrategy implements ParkingStrategy {
        public ParkingSpot findSpot(List<ParkingFloor> floors, Vehicle vehicle) {
            return floors.stream().flatMap(f -> f.getSpots().stream())
                    .filter(ParkingSpot::isFree).filter(s -> s.canFit(vehicle))
                    .findFirst().orElse(null);
        }
    }

    interface FeeStrategy {
        long calculateFeePaise(Instant entry, Instant exit);
    }

    /** Charges at least one hour and rounds a partial hour up. */
    static final class HourlyFeeStrategy implements FeeStrategy {
        private final long hourlyRatePaise;
        HourlyFeeStrategy(long hourlyRatePaise) {
            if (hourlyRatePaise < 0) throw new IllegalArgumentException("Rate cannot be negative");
            this.hourlyRatePaise = hourlyRatePaise;
        }
        public long calculateFeePaise(Instant entry, Instant exit) {
            if (exit.isBefore(entry)) throw new IllegalArgumentException("Exit before entry");
            long seconds = Duration.between(entry, exit).getSeconds();
            long hours = Math.max(1, (seconds + 3599) / 3600);
            return Math.multiplyExact(hours, hourlyRatePaise);
        }
    }

    static final class ParkingTicket {
        final String ticketId = UUID.randomUUID().toString();
        final Vehicle vehicle;
        final ParkingSpot spot;
        final Instant entryTime = Instant.now();
        ParkingTicket(Vehicle vehicle, ParkingSpot spot) { this.vehicle = vehicle; this.spot = spot; }
    }

    static final class ParkingService {
        private final ParkingLotModel lot;
        private final ParkingStrategy allocationStrategy;
        private final FeeStrategy feeStrategy;
        private final Map<String, ParkingTicket> activeTickets = new HashMap<>();
        ParkingService(ParkingLotModel lot, ParkingStrategy allocationStrategy, FeeStrategy feeStrategy) {
            this.lot = Objects.requireNonNull(lot);
            this.allocationStrategy = Objects.requireNonNull(allocationStrategy);
            this.feeStrategy = Objects.requireNonNull(feeStrategy);
        }

        /** Atomic only inside this JVM; a multi-server version needs DB constraints/transactions. */
        synchronized ParkingTicket enter(Vehicle vehicle) {
            if (activeTickets.containsKey(vehicle.registrationNumber))
                throw new IllegalStateException("Vehicle is already parked");
            ParkingSpot spot = allocationStrategy.findSpot(lot.getFloors(), vehicle);
            if (spot == null) throw new IllegalStateException("No compatible spot available");
            spot.park(vehicle);
            ParkingTicket ticket = new ParkingTicket(vehicle, spot);
            activeTickets.put(vehicle.registrationNumber, ticket);
            return ticket;
        }

        synchronized long exit(String registrationNumber) {
            ParkingTicket ticket = activeTickets.remove(registrationNumber);
            if (ticket == null) throw new NoSuchElementException("No active ticket");
            long fee = feeStrategy.calculateFeePaise(ticket.entryTime, Instant.now());
            ticket.spot.vacate();
            return fee;
        }

        long availableSpotCount() {
            return lot.getFloors().stream().flatMap(f -> f.getSpots().stream())
                    .filter(ParkingSpot::isFree).count();
        }
    }

    public static void main(String[] args) {
        ParkingLotModel lot = new ParkingLotModel("City Centre Parking");
        ParkingFloor ground = new ParkingFloor(0);
        ground.addSpot(new ParkingSpot("G-M-01", SpotType.MOTORCYCLE));
        ground.addSpot(new ParkingSpot("G-C-01", SpotType.COMPACT));
        ground.addSpot(new ParkingSpot("G-L-01", SpotType.LARGE));
        lot.addFloor(ground);

        ParkingService service = new ParkingService(lot,
                new FirstAvailableStrategy(), new HourlyFeeStrategy(3000)); // ₹30/hour
        Vehicle car = new Vehicle("TS09AB1234", VehicleType.CAR);
        ParkingTicket ticket = service.enter(car);
        System.out.println("Ticket: " + ticket.ticketId);
        System.out.println("Allocated spot: " + ticket.spot.id);
        System.out.println("Free spots: " + service.availableSpotCount());
        long feePaise = service.exit(car.registrationNumber);
        System.out.printf("Exit fee: ₹%.2f%n", feePaise / 100.0);
        System.out.println("Free spots after exit: " + service.availableSpotCount());
    }
}
