package parking;

import java.util.*;

/**
 * Singleton ParkingLot that manages floors, tickets, and pricing.
 */
public class ParkingLot {
    private static ParkingLot instance;

    private final String name;
    private final List<ParkingFloor> floors = new ArrayList<>();
    private final Map<String, ParkingTicket> activeTickets = new HashMap<>();
    private PricingStrategy pricingStrategy;

    private ParkingLot(String name) {
        this.name = name;
        this.pricingStrategy = new HourlyPricing();   // default
    }

    public static synchronized ParkingLot getInstance(String name) {
        if (instance == null) instance = new ParkingLot(name);
        return instance;
    }

    // ---- configuration ------------------------------------------------

    public void addFloor(ParkingFloor floor) { floors.add(floor); }

    public void setPricingStrategy(PricingStrategy strategy) {
        this.pricingStrategy = strategy;
    }

    // ---- operations ---------------------------------------------------

    /**
     * Parks a vehicle. Searches floors top-to-bottom for an available spot.
     * @return ticket if successful, empty if lot is full.
     */
    public Optional<ParkingTicket> parkVehicle(Vehicle vehicle) {
        for (ParkingFloor floor : floors) {
            Optional<ParkingSpot> spot = floor.getAvailableSpot(vehicle.getType());
            if (spot.isPresent()) {
                spot.get().park(vehicle);
                ParkingTicket ticket = new ParkingTicket(vehicle, spot.get());
                activeTickets.put(ticket.getTicketId(), ticket);
                return Optional.of(ticket);
            }
        }
        return Optional.empty();
    }

    /**
     * Removes vehicle by ticket ID.
     * @return fee charged, or -1 if ticket not found.
     */
    public double removeVehicle(String ticketId) {
        ParkingTicket ticket = activeTickets.remove(ticketId);
        if (ticket == null) {
            System.out.println("Ticket not found: " + ticketId);
            return -1;
        }
        ticket.checkout();
        ticket.getSpot().removeVehicle();
        return pricingStrategy.calculateFee(ticket);
    }

    /**
     * Prints availability across all floors.
     */
    public void checkAvailability() {
        System.out.println("\n====== Availability Report: " + name + " ======");
        for (ParkingFloor floor : floors) {
            Map<VehicleType, Long> avail = floor.availabilityByType();
            System.out.printf("Floor %d | MOTORCYCLE: %d | CAR: %d | TRUCK: %d | Total: %d%n",
                    floor.getFloorNumber(),
                    avail.getOrDefault(VehicleType.MOTORCYCLE, 0L),
                    avail.getOrDefault(VehicleType.CAR, 0L),
                    avail.getOrDefault(VehicleType.TRUCK, 0L),
                    floor.totalAvailable());
        }
        System.out.println("Pricing: " + pricingStrategy);
        System.out.println("==========================================\n");
    }

    // reset singleton for testing
    static void reset() { instance = null; }
}
