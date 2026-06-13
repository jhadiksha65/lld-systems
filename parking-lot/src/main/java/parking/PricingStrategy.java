package parking;

/**
 * Strategy pattern for pricing.
 * Two policies are provided:
 *   1. FlatRatePricing  – fixed fee regardless of duration
 *   2. HourlyPricing    – charge per hour (partial hours rounded up)
 */
public interface PricingStrategy {
    double calculateFee(ParkingTicket ticket);
}

class FlatRatePricing implements PricingStrategy {
    private final double flatRate;

    public FlatRatePricing(double flatRate) {
        this.flatRate = flatRate;
    }

    @Override
    public double calculateFee(ParkingTicket ticket) {
        return flatRate;
    }

    @Override
    public String toString() { return "FlatRate(₹" + flatRate + ")"; }
}

class HourlyPricing implements PricingStrategy {
    // Rate per hour for each vehicle type
    private static final double MOTORCYCLE_RATE = 20.0;
    private static final double CAR_RATE         = 50.0;
    private static final double TRUCK_RATE        = 100.0;

    @Override
    public double calculateFee(ParkingTicket ticket) {
        long minutes = ticket.getDurationMinutes();
        // Minimum 1 hour
        long hours = Math.max(1, (long) Math.ceil(minutes / 60.0));

        double rate = switch (ticket.getVehicle().getType()) {
            case MOTORCYCLE -> MOTORCYCLE_RATE;
            case CAR        -> CAR_RATE;
            case TRUCK      -> TRUCK_RATE;
        };
        return hours * rate;
    }

    @Override
    public String toString() {
        return "HourlyRate(MOTORCYCLE=₹20/hr, CAR=₹50/hr, TRUCK=₹100/hr)";
    }
}
