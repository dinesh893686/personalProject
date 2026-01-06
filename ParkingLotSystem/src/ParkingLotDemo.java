import java.util.Arrays;
import java.util.List;

/**
 * Command-line harness exercising the ParkingLot APIs against the provided test cases.
 * Mirrors the problem statement scenarios so behavior can be visually validated.
 */
public class ParkingLotDemo {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("       PARKING LOT SYSTEM DEMO");
        System.out.println("========================================\n");

        scenario1BasicParkingAndUnparking();
        scenario2MultiFloorParking();
        scenario3RevenueTracking();

        System.out.println("========================================");
        System.out.println("      ALL PARKING SCENARIOS DONE");
        System.out.println("========================================");
    }

    /**
     * Test Case 1 from the prompt: validates basic park/unpark flow on a single floor.
     */
    private static void scenario1BasicParkingAndUnparking() {
        System.out.println("\n>>> Scenario 1: Basic Parking and Unparking <<<\n");

        // Initialize lot with a single floor containing dedicated slots for each type.
        ParkingLot parkingLot = new ParkingLot(List.of(
            buildFloor(1, VehicleType.BIKE, VehicleType.CAR, VehicleType.TRUCK)
        ));

        // Park the two vehicles as described in the expected output.
        ParkingTicket ticket1 = parkingLot.parkVehicle(new Vehicle("KA01AB1234", VehicleType.BIKE));
        ParkingTicket ticket2 = parkingLot.parkVehicle(new Vehicle("KA02CD5678", VehicleType.CAR));

        // Display remaining availability for bikes before unparking.
        System.out.println("Available BIKE slots: " + parkingLot.getAvailableSlots(VehicleType.BIKE));

        // Unpark the bike and show the slot count returning to one.
        parkingLot.unparkVehicle(ticket1.getTicketId());
        System.out.println("Available BIKE slots: " + parkingLot.getAvailableSlots(VehicleType.BIKE));

        // Print a summary snapshot illustrating the current allocation state.
        parkingLot.printStatus();
    }

    /**
     * Test Case 2 from the prompt: ensures nearest slot selection across floors.
     */
    private static void scenario2MultiFloorParking() {
        System.out.println("\n>>> Scenario 2: Multi-Floor Parking <<<\n");

        // Compose a lot with two floors to verify nearest-slot selection.
        ParkingLot parkingLot = new ParkingLot(Arrays.asList(
            buildFloor(1, VehicleType.BIKE, VehicleType.CAR),
            buildFloor(2, VehicleType.CAR, VehicleType.TRUCK)
        ));

        // Park vehicles in the sequence specified in the scenario.
        parkingLot.parkVehicle(new Vehicle("MH01AA1111", VehicleType.CAR));
        parkingLot.parkVehicle(new Vehicle("MH02BB2222", VehicleType.TRUCK));
        parkingLot.parkVehicle(new Vehicle("MH03CC3333", VehicleType.BIKE));

        // Confirm car slots are exhausted afterward.
        System.out.println("Available CAR slots: " + parkingLot.getAvailableSlots(VehicleType.CAR));
        parkingLot.printStatus();
    }

    /**
     * Test Case 3 from the prompt: validates revenue tracking for exits.
     */
    private static void scenario3RevenueTracking() {
        System.out.println("\n>>> Scenario 3: Revenue Tracking <<<\n");

        // Configure fees implicitly via VehicleType enum and perform transactions.
        ParkingLot parkingLot = new ParkingLot(List.of(
            buildFloor(1, VehicleType.BIKE, VehicleType.CAR, VehicleType.CAR)
        ));

        // Record tickets for later unpark operations.
        ParkingTicket carTicket = parkingLot.parkVehicle(new Vehicle("KA01AA9999", VehicleType.CAR));
        ParkingTicket bikeTicket = parkingLot.parkVehicle(new Vehicle("KA01BB8888", VehicleType.BIKE));

        // Exit both vehicles to trigger revenue accumulation.
        parkingLot.unparkVehicle(carTicket.getTicketId());
        parkingLot.unparkVehicle(bikeTicket.getTicketId());

        // Display cumulative revenue and final layout for verification.
        System.out.println("Total revenue collected: INR " + parkingLot.getTotalRevenue());
        parkingLot.printStatus();
    }

    /**
     * Helper factory that builds a floor with sequential slot numbers based on provided types.
     */
    private static ParkingFloor buildFloor(int floorNumber, VehicleType... slotTypes) {
        // Construct slots sequentially ensuring slot numbering starts at one and increments by one.
        List<ParkingSlot> slots = new java.util.ArrayList<>();
        for (int i = 0; i < slotTypes.length; i++) {
            slots.add(new ParkingSlot(floorNumber, i + 1, slotTypes[i]));
        }
        return new ParkingFloor(floorNumber, slots);
    }
}

