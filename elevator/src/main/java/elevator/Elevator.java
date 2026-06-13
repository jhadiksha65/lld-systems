package elevator;

import java.util.TreeSet;

/**
 * A single elevator with a sorted set of pending destination floors.
 * Movement is simulated floor-by-floor.
 */
public class Elevator {
    private final int id;
    private int currentFloor;
    private Direction direction;
    private DoorStatus doorStatus;
    private final TreeSet<Integer> destinations = new TreeSet<>();

    public Elevator(int id, int startFloor) {
        this.id = id;
        this.currentFloor = startFloor;
        this.direction = Direction.IDLE;
        this.doorStatus = DoorStatus.CLOSED;
    }

    /** Add a stop (picks up from sourceFloor, drops at destFloor). */
    public void addRequest(ElevatorRequest request) {
        destinations.add(request.getSourceFloor());
        destinations.add(request.getDestinationFloor());
        updateDirection();
    }

    /** Simulate one step of movement. Returns true if still moving. */
    public boolean step() {
        if (destinations.isEmpty()) {
            direction = Direction.IDLE;
            return false;
        }

        int next = getNextStop();
        if (currentFloor == next) {
            openDoor();
            destinations.remove(next);
            closeDoor();
            updateDirection();
        } else {
            currentFloor += (currentFloor < next) ? 1 : -1;
            System.out.printf("  Elevator %d moving %s → floor %d%n", id, direction, currentFloor);
        }
        return !destinations.isEmpty();
    }

    /** Run until all destinations are served. */
    public void run() {
        System.out.printf("%n[Elevator %d] Starting at floor %d with stops: %s%n", id, currentFloor, destinations);
        while (!destinations.isEmpty()) {
            step();
        }
        System.out.printf("[Elevator %d] All stops served. Now IDLE at floor %d.%n%n", id, currentFloor);
    }

    private int getNextStop() {
        if (direction == Direction.UP) {
            Integer higher = destinations.ceiling(currentFloor);
            return higher != null ? higher : destinations.first();
        } else {
            Integer lower = destinations.floor(currentFloor);
            return lower != null ? lower : destinations.last();
        }
    }

    private void openDoor() {
        doorStatus = DoorStatus.OPEN;
        System.out.printf("  Elevator %d → floor %d: DOORS OPEN ✓%n", id, currentFloor);
    }

    private void closeDoor() {
        doorStatus = DoorStatus.CLOSED;
        System.out.printf("  Elevator %d → floor %d: DOORS CLOSED%n", id, currentFloor);
    }

    private void updateDirection() {
        if (destinations.isEmpty()) {
            direction = Direction.IDLE;
        } else if (destinations.last() > currentFloor) {
            direction = Direction.UP;
        } else {
            direction = Direction.DOWN;
        }
    }

    // ---- state accessors ----
    public int getId() { return id; }
    public int getCurrentFloor() { return currentFloor; }
    public Direction getDirection() { return direction; }
    public DoorStatus getDoorStatus() { return doorStatus; }
    public boolean isIdle() { return direction == Direction.IDLE; }

    /** Cost metric for assignment: how far the elevator is from a floor. */
    public int distanceTo(int floor) { return Math.abs(currentFloor - floor); }

    @Override
    public String toString() {
        return String.format("Elevator{id=%d, floor=%d, dir=%s, door=%s, stops=%s}",
                id, currentFloor, direction, doorStatus, destinations);
    }
}
