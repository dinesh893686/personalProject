import java.time.LocalDateTime;
import java.util.UUID;

public class Reservation {
    private final String reservationId;
    private final String memberId;
    private final String isbn;
    private final LocalDateTime requestedAt;
    private ReservationStatus status;
    private LocalDateTime fulfilledAt;

    public Reservation(String memberId, String isbn) {
        this.reservationId = UUID.randomUUID().toString();
        this.memberId = memberId;
        this.isbn = isbn;
        this.requestedAt = LocalDateTime.now();
        this.status = ReservationStatus.WAITING;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getIsbn() {
        return isbn;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public LocalDateTime getFulfilledAt() {
        return fulfilledAt;
    }

    public void markCompleted() {
        this.status = ReservationStatus.COMPLETED;
        this.fulfilledAt = LocalDateTime.now();
    }

    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
        this.fulfilledAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Reservation{" +
            "reservationId='" + reservationId + '\'' +
            ", memberId='" + memberId + '\'' +
            ", isbn='" + isbn + '\'' +
            ", status=" + status +
            '}';
    }
}












