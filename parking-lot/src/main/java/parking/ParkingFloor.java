package parking;

import java.util.*;

public class ParkingFloor {
    private final int floorNumber;
    private final Map<VehicleType, List<ParkingSpot>> spotsByType = new EnumMap<>(VehicleType.class);

    public ParkingFloor(int floorNumber, int motorcycleSpots, int carSpots, int truckSpots) {
        this.floorNumber = floorNumber;
        spotsByType.put(VehicleType.MOTORCYCLE, new ArrayList<>());
        spotsByType.put(VehicleType.CAR, new ArrayList<>());
        spotsByType.put(VehicleType.TRUCK, new ArrayList<>());

        int id = floorNumber * 1000;
        for (int i = 0; i < motorcycleSpots; i++)
            spotsByType.get(VehicleType.MOTORCYCLE).add(new ParkingSpot(++id, floorNumber, VehicleType.MOTORCYCLE));
        for (int i = 0; i < carSpots; i++)
            spotsByType.get(VehicleType.CAR).add(new ParkingSpot(++id, floorNumber, VehicleType.CAR));
        for (int i = 0; i < truckSpots; i++)
            spotsByType.get(VehicleType.TRUCK).add(new ParkingSpot(++id, floorNumber, VehicleType.TRUCK));
    }

    /** Returns the first available spot for the given vehicle type, or empty. */
    public Optional<ParkingSpot> getAvailableSpot(VehicleType type) {
        return spotsByType.getOrDefault(type, List.of())
                .stream()
                .filter(ParkingSpot::isAvailable)
                .findFirst();
    }

    public Map<VehicleType, Long> availabilityByType() {
        Map<VehicleType, Long> result = new EnumMap<>(VehicleType.class);
        spotsByType.forEach((type, spots) ->
            result.put(type, spots.stream().filter(ParkingSpot::isAvailable).count()));
        return result;
    }

    public long totalAvailable() {
        return spotsByType.values().stream()
                .flatMap(Collection::stream)
                .filter(ParkingSpot::isAvailable)
                .count();
    }

    public int getFloorNumber() { return floorNumber; }
}
