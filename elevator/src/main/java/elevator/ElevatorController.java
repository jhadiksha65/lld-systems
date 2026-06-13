package elevator;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controls M elevators across N floors.
 *
 * Assignment priority:
 *   1. Elevator already moving toward the request floor (same direction)
 *   2. Idle elevator (closest first)
 *   3. Any closest elevator
 */
public class ElevatorController {
    private final int totalFloors;
    private final List<Elevator> elevators = new ArrayList<>();

    public ElevatorController(int totalFloors, int numElevators) {
        this.totalFloors = totalFloors;
        for (int i = 1; i <= numElevators; i++) {
            elevators.add(new Elevator(i, 1));   // all start at floor 1
        }
        System.out.printf("Building: %d floors, %d elevators initialized.%n", totalFloors, numElevators);
    }

    /**
     * Assign the best elevator to the request and add the stops.
     */
    public Elevator assignElevator(ElevatorRequest request) {
        validateFloors(request);
        Elevator best = selectBest(request);
        best.addRequest(request);
        System.out.printf("Assigned Elevator %d for %s%n", best.getId(), request);
        return best;
    }

    private Elevator selectBest(ElevatorRequest request) {
        int src = request.getSourceFloor();
        Direction reqDir = request.getDirection();

        // Priority 1: already moving toward the source floor in the same direction
        Optional<Elevator> enRoute = elevators.stream()
                .filter(e -> !e.isIdle())
                .filter(e -> e.getDirection() == reqDir)
                .filter(e -> reqDir == Direction.UP
                        ? e.getCurrentFloor() <= src
                        : e.getCurrentFloor() >= src)
                .min((a, b) -> a.distanceTo(src) - b.distanceTo(src));
        if (enRoute.isPresent()) return enRoute.get();

        // Priority 2: idle elevator, closest first
        Optional<Elevator> idle = elevators.stream()
                .filter(Elevator::isIdle)
                .min((a, b) -> a.distanceTo(src) - b.distanceTo(src));
        if (idle.isPresent()) return idle.get();

        // Priority 3: any closest elevator
        return elevators.stream()
                .min((a, b) -> a.distanceTo(src) - b.distanceTo(src))
                .orElseThrow();
    }

    private void validateFloors(ElevatorRequest request) {
        if (request.getSourceFloor() < 1 || request.getSourceFloor() > totalFloors
                || request.getDestinationFloor() < 1 || request.getDestinationFloor() > totalFloors) {
            throw new IllegalArgumentException("Floor out of range [1.." + totalFloors + "]");
        }
    }

    public void printStatus() {
        System.out.println("\n--- Elevator Status ---");
        elevators.forEach(System.out::println);
        System.out.println("-----------------------\n");
    }

    public List<Elevator> getElevators() { return elevators; }
}
