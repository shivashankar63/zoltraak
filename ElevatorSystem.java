import java.util.*;

/**
 * LLD QUESTION 6: ELEVATOR SYSTEM
 * Java 17+. Compile: javac ElevatorSystem.java | Run: java ElevatorSystem
 * Demonstrates elevator state, stop queues, scheduling policy and controller.
 */
public class ElevatorSystem {
    enum Direction { UP, DOWN, IDLE }
    enum DoorState { OPEN, CLOSED }

    static final class ElevatorRequest {
        final int sourceFloor, destinationFloor;
        ElevatorRequest(int sourceFloor, int destinationFloor) {
            if (sourceFloor == destinationFloor) throw new IllegalArgumentException("Source and destination must differ");
            this.sourceFloor = sourceFloor;
            this.destinationFloor = destinationFloor;
        }
    }

    static final class Elevator {
        final int id;
        final int minFloor, maxFloor;
        private int currentFloor;
        private Direction direction = Direction.IDLE;
        private DoorState doorState = DoorState.CLOSED;
        private final NavigableSet<Integer> upwardStops = new TreeSet<>();
        private final NavigableSet<Integer> downwardStops = new TreeSet<>(Comparator.reverseOrder());

        Elevator(int id, int initialFloor, int minFloor, int maxFloor) {
            if (minFloor > initialFloor || initialFloor > maxFloor) throw new IllegalArgumentException("Invalid elevator floors");
            this.id = id; this.currentFloor = initialFloor; this.minFloor = minFloor; this.maxFloor = maxFloor;
        }
        synchronized int getCurrentFloor() { return currentFloor; }
        synchronized Direction getDirection() { return direction; }
        synchronized DoorState getDoorState() { return doorState; }
        synchronized int pendingStops() { return upwardStops.size() + downwardStops.size(); }

        synchronized void addStop(int floor) {
            if (floor < minFloor || floor > maxFloor) throw new IllegalArgumentException("Floor outside elevator range");
            if (floor == currentFloor) { doorState = DoorState.OPEN; return; }
            if (floor > currentFloor) upwardStops.add(floor);
            else downwardStops.add(floor);
            updateDirection();
        }

        /** One simulation tick: move one floor or complete a door-open cycle. */
        synchronized void step() {
            if (doorState == DoorState.OPEN) {
                doorState = DoorState.CLOSED;
                return;
            }
            updateDirection();
            if (direction == Direction.UP && !upwardStops.isEmpty()) {
                currentFloor++;
                if (upwardStops.remove(currentFloor)) doorState = DoorState.OPEN;
            } else if (direction == Direction.DOWN && !downwardStops.isEmpty()) {
                currentFloor--;
                if (downwardStops.remove(currentFloor)) doorState = DoorState.OPEN;
            }
            updateDirection();
        }

        private void updateDirection() {
            if (direction == Direction.UP && upwardStops.isEmpty() && !downwardStops.isEmpty()) direction = Direction.DOWN;
            else if (direction == Direction.DOWN && downwardStops.isEmpty() && !upwardStops.isEmpty()) direction = Direction.UP;
            else if (direction == Direction.IDLE) {
                if (!upwardStops.isEmpty()) direction = Direction.UP;
                else if (!downwardStops.isEmpty()) direction = Direction.DOWN;
            }
            if (upwardStops.isEmpty() && downwardStops.isEmpty()) direction = Direction.IDLE;
        }
    }

    interface ElevatorSchedulingStrategy {
        Elevator choose(List<Elevator> elevators, ElevatorRequest request);
    }

    /** Chooses the nearest idle elevator or one already moving toward the pickup floor. */
    static final class NearestSuitableElevatorStrategy implements ElevatorSchedulingStrategy {
        public Elevator choose(List<Elevator> elevators, ElevatorRequest request) {
            return elevators.stream().min(Comparator.comparingInt(e -> cost(e, request.sourceFloor)))
                    .orElseThrow(() -> new IllegalStateException("No elevators configured"));
        }
        private int cost(Elevator e, int pickupFloor) {
            int distance = Math.abs(e.getCurrentFloor() - pickupFloor);
            boolean movingAway = (e.getDirection() == Direction.UP && pickupFloor < e.getCurrentFloor())
                    || (e.getDirection() == Direction.DOWN && pickupFloor > e.getCurrentFloor());
            int directionPenalty = movingAway ? 100 : 0;
            int loadPenalty = e.pendingStops() * 2;
            return distance + directionPenalty + loadPenalty;
        }
    }

    static final class ElevatorController {
        private final List<Elevator> elevators;
        private final ElevatorSchedulingStrategy strategy;
        ElevatorController(List<Elevator> elevators, ElevatorSchedulingStrategy strategy) {
            if (elevators == null || elevators.isEmpty()) throw new IllegalArgumentException("At least one elevator required");
            this.elevators = List.copyOf(elevators);
            this.strategy = Objects.requireNonNull(strategy);
        }
        synchronized int submitRequest(ElevatorRequest request) {
            Elevator selected = strategy.choose(elevators, request);
            selected.addStop(request.sourceFloor);
            selected.addStop(request.destinationFloor);
            return selected.id;
        }
        void advanceAllOneTick() { elevators.forEach(Elevator::step); }
        List<Elevator> getElevators() { return elevators; }
    }

    public static void main(String[] args) {
        List<Elevator> elevators = List.of(
                new Elevator(1, 0, 0, 15),
                new Elevator(2, 8, 0, 15),
                new Elevator(3, 3, 0, 15));
        ElevatorController controller = new ElevatorController(elevators, new NearestSuitableElevatorStrategy());

        int assignedId = controller.submitRequest(new ElevatorRequest(5, 11));
        System.out.println("Request assigned to elevator: " + assignedId);
        for (int tick = 1; tick <= 15; tick++) {
            controller.advanceAllOneTick();
            System.out.println("Tick " + tick);
            for (Elevator e : controller.getElevators())
                System.out.println("  Elevator " + e.id + " floor=" + e.getCurrentFloor()
                        + " direction=" + e.getDirection() + " door=" + e.getDoorState());
        }
    }
}
