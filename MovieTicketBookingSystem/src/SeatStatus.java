// SeatStatus tracks the lifecycle state of a seat for a particular show.
public enum SeatStatus {
    // AVAILABLE means the seat can be booked by any customer.
    AVAILABLE,
    // BLOCKED indicates the seat is temporarily held pending payment.
    BLOCKED,
    // BOOKED signals that the seat is confirmed and unavailable to others.
    BOOKED
}

