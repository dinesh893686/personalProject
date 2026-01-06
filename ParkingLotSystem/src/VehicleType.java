/**
 * Enumerates supported vehicle categories within the parking lot.
 * Each type also carries its corresponding parking fee so that the
 * lot can compute revenue consistently without hard-coded conditionals.
 */
public enum VehicleType {
    /** Represents a two-wheeler spot occupant such as bikes or scooters. */
    BIKE(10),
    /** Represents standard four-wheeler passenger vehicles. */
    CAR(20),
    /** Represents heavy-duty vehicles requiring larger spots. */
    TRUCK(50);

    /** Parking fee charged whenever a vehicle of this type exits the lot. */
    private final int parkingFee;

    VehicleType(int parkingFee) {
        this.parkingFee = parkingFee;
    }

    /**
     * Exposes the configured fee for downstream calculations.
     *
     * @return flat parking fee in rupees for this vehicle type.
     */
    public int getParkingFee() {
        return parkingFee;
    }
}

