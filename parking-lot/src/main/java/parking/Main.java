package parking;

import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        // Setup: 3-floor lot
        ParkingLot lot = ParkingLot.getInstance("TechPark Parking");
        lot.addFloor(new ParkingFloor(1, 5, 10, 2));  // floor 1: 5 moto, 10 car, 2 truck
        lot.addFloor(new ParkingFloor(2, 5, 10, 2));
        lot.addFloor(new ParkingFloor(3, 0, 20, 0));

        // Default: HourlyPricing
        lot.checkAvailability();

        // Park vehicles
        Vehicle car1    = new Vehicle("MH12AB1234", VehicleType.CAR);
        Vehicle bike1   = new Vehicle("MH12XY5678", VehicleType.MOTORCYCLE);
        Vehicle truck1  = new Vehicle("MH04CD9999", VehicleType.TRUCK);

        Optional<ParkingTicket> t1 = lot.parkVehicle(car1);
        Optional<ParkingTicket> t2 = lot.parkVehicle(bike1);
        Optional<ParkingTicket> t3 = lot.parkVehicle(truck1);

        t1.ifPresent(t -> System.out.println("Parked: " + t));
        t2.ifPresent(t -> System.out.println("Parked: " + t));
        t3.ifPresent(t -> System.out.println("Parked: " + t));

        lot.checkAvailability();

        // Remove vehicles
        t1.ifPresent(t -> {
            double fee = lot.removeVehicle(t.getTicketId());
            System.out.printf("Removed %s | Fee: ₹%.2f%n", t.getVehicle().getVehicleNumber(), fee);
        });

        // Switch to flat-rate and park again
        lot.setPricingStrategy(new FlatRatePricing(100.0));
        Optional<ParkingTicket> t4 = lot.parkVehicle(new Vehicle("DL1SB2020", VehicleType.CAR));
        t4.ifPresent(t -> {
            double fee = lot.removeVehicle(t.getTicketId());
            System.out.printf("Flat-rate exit for %s | Fee: ₹%.2f%n", t.getVehicle().getVehicleNumber(), fee);
        });

        lot.checkAvailability();
    }
}
