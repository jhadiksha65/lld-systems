package elevator;

public class ElevatorRequest {
    private final int sourceFloor;
    private final int destinationFloor;
    private final Direction direction;

    public ElevatorRequest(int sourceFloor, int destinationFloor) {
        this.sourceFloor = sourceFloor;
        this.destinationFloor = destinationFloor;
        this.direction = destinationFloor > sourceFloor ? Direction.UP : Direction.DOWN;
    }

    public int getSourceFloor() { return sourceFloor; }
    public int getDestinationFloor() { return destinationFloor; }
    public Direction getDirection() { return direction; }

    @Override
    public String toString() {
        return "Request{from=" + sourceFloor + ", to=" + destinationFloor + ", dir=" + direction + "}";
    }
}
