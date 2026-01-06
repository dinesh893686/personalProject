// BookingStatus expresses the current lifecycle phase of a ticket booking.
public enum BookingStatus {
    // PENDING means seats are blocked but payment confirmation is outstanding.
    PENDING,
    // CONFIRMED indicates payment succeeded and seats are finalized.
    CONFIRMED,
    // CANCELLED represents either user-cancelled or payment-failed bookings.
    CANCELLED
}

