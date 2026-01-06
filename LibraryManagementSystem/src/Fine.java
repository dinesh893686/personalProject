import java.time.LocalDateTime;
import java.util.UUID;

public class Fine {
    private final String fineId;
    private final String memberId;
    private final String loanId;
    private final double amount;
    private final String reason;
    private final LocalDateTime createdAt;
    private FineStatus status;

    public Fine(String memberId, String loanId, double amount, String reason) {
        if (amount < 0) {
            throw new IllegalArgumentException("Fine amount cannot be negative");
        }
        this.fineId = UUID.randomUUID().toString();
        this.memberId = memberId;
        this.loanId = loanId;
        this.amount = amount;
        this.reason = reason;
        this.status = FineStatus.UNPAID;
        this.createdAt = LocalDateTime.now();
    }

    public String getFineId() {
        return fineId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getLoanId() {
        return loanId;
    }

    public double getAmount() {
        return amount;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public FineStatus getStatus() {
        return status;
    }

    public void markPaid() {
        this.status = FineStatus.PAID;
    }

    public void forgive() {
        this.status = FineStatus.FORGIVEN;
    }

    @Override
    public String toString() {
        return "Fine{" +
            "fineId='" + fineId + '\'' +
            ", amount=" + amount +
            ", status=" + status +
            ", reason='" + reason + '\'' +
            '}';
    }
}












