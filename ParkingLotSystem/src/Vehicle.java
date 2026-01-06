/**
 * Represents a vehicle requesting parking within the parking lot.
 * Maintains immutable metadata such as registration number and type
 * so that allocation logic can reference these details safely across threads.
 */
public class Vehicle {

    /** Unique identifier assigned by vehicle registration authorities. */
    private final String registrationNumber;
    /** Category of the vehicle used to find a compatible slot. */
    private final VehicleType vehicleType;

    /**
     * Creates a new vehicle record.
     *
     * @param registrationNumber unique license plate value.
     * @param vehicleType        supported parking category.
     */
    public Vehicle(String registrationNumber, VehicleType vehicleType) {
        if (registrationNumber == null || registrationNumber.isBlank()) {
            throw new IllegalArgumentException("Registration number must be provided");
        }
        if (vehicleType == null) {
            throw new IllegalArgumentException("Vehicle type is mandatory");
        }
        this.registrationNumber = registrationNumber;
        this.vehicleType = vehicleType;
    }

    /** @return license plate string used on tickets and logs. */
    public String getRegistrationNumber() {
        return registrationNumber;
    }

    /** @return vehicle type that determines slot compatibility. */
    public VehicleType getVehicleType() {
        return vehicleType;
    }

    @Override
    public String toString() {
        return "Vehicle{" + registrationNumber + ", type=" + vehicleType + "}";
    }
}

