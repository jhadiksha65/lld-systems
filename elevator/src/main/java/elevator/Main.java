package elevator;

public class Main {
    public static void main(String[] args) {
        ElevatorController controller = new ElevatorController(15, 3);

        // Multiple requests
        ElevatorRequest r1 = new ElevatorRequest(1, 10);
        ElevatorRequest r2 = new ElevatorRequest(3, 7);
        ElevatorRequest r3 = new ElevatorRequest(12, 2);
        ElevatorRequest r4 = new ElevatorRequest(5, 15);

        controller.printStatus();

        Elevator e1 = controller.assignElevator(r1);
        Elevator e2 = controller.assignElevator(r2);
        Elevator e3 = controller.assignElevator(r3);
        Elevator e4 = controller.assignElevator(r4);

        controller.printStatus();

        // Run elevators
        e1.run();
        e2.run();
        e3.run();
        // e4 is likely the same elevator as e2 or e3, already ran; just check
        controller.printStatus();
    }
}
