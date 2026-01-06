import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

public class Member {
    private final String memberId;
    private final String name;
    private final String email;
    private boolean accountActive = true;
    private final List<Fine> fines = new ArrayList<>();
    private final Deque<Reservation> reservations = new ArrayDeque<>();
    private final List<Loan> loans = new ArrayList<>();
    private LocalDateTime lastActivityAt = LocalDateTime.now();

    public Member(String memberId, String name, String email) {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("MemberId must be provided");
        }
        this.memberId = memberId;
        this.name = Objects.requireNonNull(name, "Name must be provided");
        this.email = Objects.requireNonNull(email, "Email must be provided");
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public boolean isAccountActive() {
        return accountActive;
    }

    public void deactivateAccount() {
        this.accountActive = false;
    }

    public void activateAccount() {
        this.accountActive = true;
    }

    public List<Fine> getFines() {
        return fines;
    }

    public List<Loan> getLoans() {
        return loans;
    }

    public Deque<Reservation> getReservations() {
        return reservations;
    }

    public LocalDateTime getLastActivityAt() {
        return lastActivityAt;
    }

    public void recordActivity() {
        this.lastActivityAt = LocalDateTime.now();
    }

    public double getOutstandingFineAmount() {
        return fines.stream()
            .filter(f -> f.getStatus() == FineStatus.UNPAID)
            .mapToDouble(Fine::getAmount)
            .sum();
    }

    @Override
    public String toString() {
        return "Member{" +
            "memberId='" + memberId + '\'' +
            ", name='" + name + '\'' +
            ", email='" + email + '\'' +
            ", outstandingFine=" + getOutstandingFineAmount() +
            '}';
    }
}

