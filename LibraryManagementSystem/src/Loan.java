import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class Loan {
    private final String loanId;
    private final String memberId;
    private final BookItem bookItem;
    private final LocalDateTime checkedOutAt;
    private final LocalDate dueDate;
    private LocalDateTime returnedAt;
    private LoanStatus status;

    public Loan(String memberId, BookItem bookItem, int loanDays) {
        this.loanId = UUID.randomUUID().toString();
        this.memberId = memberId;
        this.bookItem = bookItem;
        this.checkedOutAt = LocalDateTime.now();
        this.dueDate = LocalDate.now().plusDays(loanDays);
        this.status = LoanStatus.ACTIVE;
    }

    public String getLoanId() {
        return loanId;
    }

    public String getMemberId() {
        return memberId;
    }

    public BookItem getBookItem() {
        return bookItem;
    }

    public LocalDateTime getCheckedOutAt() {
        return checkedOutAt;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public void markReturned() {
        this.returnedAt = LocalDateTime.now();
        this.status = LoanStatus.RETURNED;
    }

    public long daysOverdue() {
        LocalDate referenceDate = returnedAt == null ? LocalDate.now() : returnedAt.toLocalDate();
        long diff = Duration.between(dueDate.atStartOfDay(), referenceDate.atStartOfDay()).toDays();
        return Math.max(0, diff);
    }

    @Override
    public String toString() {
        return "Loan{" +
            "loanId='" + loanId + '\'' +
            ", memberId='" + memberId + '\'' +
            ", bookItem=" + bookItem +
            ", dueDate=" + dueDate +
            ", status=" + status +
            '}';
    }
}

