package parking;

public class ParkingSpot {
    private final int spotId;
    private final int floorNumber;
    private final VehicleType spotType;
    private boolean isOccupied;
    private Vehicle parkedVehicle;

    public ParkingSpot(int spotId, int floorNumber, VehicleType spotType) {
        this.spotId = spotId;
        this.floorNumber = floorNumber;
        this.spotType = spotType;
        this.isOccupied = false;
    }

    public boolean isAvailable() { return !isOccupied; }

    public void park(Vehicle vehicle) {
        if (isOccupied) throw new IllegalStateException("Spot already occupied");
        this.parkedVehicle = vehicle;
        this.isOccupied = true;
    }

    public Vehicle removeVehicle() {
        Vehicle v = parkedVehicle;
        parkedVehicle = null;
        isOccupied = false;
        return v;
    }

    public int getSpotId() { return spotId; }
    public int getFloorNumber() { return floorNumber; }
    public VehicleType getSpotType() { return spotType; }
    public boolean isOccupied() { return isOccupied; }
    public Vehicle getParkedVehicle() { return parkedVehicle; }

    @Override
    public String toString() {
        return "Spot#" + spotId + "[floor=" + floorNumber + ", type=" + spotType + ", occupied=" + isOccupied + "]";
    }
}
