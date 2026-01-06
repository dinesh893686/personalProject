import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class Library {
    private final LibraryRepository repository;
    private final CatalogSearchService searchService;
    private final FineCalculator fineCalculator;
    private final NotificationService notificationService;

    private final int maxLoansPerMember;
    private final int loanPeriodDays;
    private final double maxOutstandingFine;

    public Library(LibraryRepository repository,
                   FineCalculator fineCalculator,
                   NotificationService notificationService,
                   int maxLoansPerMember,
                   int loanPeriodDays,
                   double maxOutstandingFine) {
        this.repository = Objects.requireNonNull(repository, "Repository must be provided");
        this.fineCalculator = Objects.requireNonNull(fineCalculator, "Fine calculator must be provided");
        this.notificationService = Objects.requireNonNull(notificationService, "Notification service must be provided");
        this.maxLoansPerMember = maxLoansPerMember;
        this.loanPeriodDays = loanPeriodDays;
        this.maxOutstandingFine = maxOutstandingFine;
        this.searchService = new CatalogSearchService(repository);
    }

    public void registerBook(Book book, int numberOfCopies, String rackPrefix) {
        if (numberOfCopies <= 0) {
            throw new IllegalArgumentException("Number of copies must be positive");
        }
        repository.saveBook(book);
        for (int i = 0; i < numberOfCopies; i++) {
            String barcode = book.getIsbn() + "-" + UUID.randomUUID();
            String rack = rackPrefix + "-" + (i + 1);
            BookItem bookItem = new BookItem(barcode, book, rack);
            repository.saveBookItem(bookItem);
        }
    }

    public void addMember(Member member) {
        repository.saveMember(member);
    }

    public List<Book> searchByTitle(String title) {
        return searchService.searchByTitle(title);
    }

    public List<Book> searchByAuthor(String author) {
        return searchService.searchByAuthor(author);
    }

    public List<Book> searchByCategory(String category) {
        return searchService.searchByCategory(category);
    }

    public List<Book> searchByKeyword(String keyword) {
        return searchService.searchByKeyword(keyword);
    }

    public Reservation reserveBook(String isbn, String memberId) {
        Book book = repository.findBookByIsbn(isbn)
            .orElseThrow(() -> new IllegalArgumentException("Unknown ISBN: " + isbn));
        Member member = requireActiveMember(memberId);

        Reservation reservation = new Reservation(member.getMemberId(), book.getIsbn());
        repository.enqueueReservation(reservation);
        member.getReservations().add(reservation);
        member.recordActivity();
        repository.updateMember(member);

        notificationService.notifyMember(memberId, "Reservation placed for " + book.getTitle());
        return reservation;
    }

    public Loan checkoutBook(String isbn, String memberId) {
        Member member = requireActiveMember(memberId);

        if (member.getOutstandingFineAmount() > maxOutstandingFine) {
            throw new IllegalStateException("Member has outstanding fines above threshold");
        }

        long activeLoans = member.getLoans().stream()
            .filter(loan -> loan.getStatus() == LoanStatus.ACTIVE)
            .count();
        if (activeLoans >= maxLoansPerMember) {
            throw new IllegalStateException("Member reached maximum active loans");
        }

        Reservation nextReservation = repository.peekNextReservation(isbn).orElse(null);
        if (nextReservation != null && !nextReservation.getMemberId().equals(memberId)) {
            throw new IllegalStateException("Book reserved for another member");
        }

        BookItem bookItem = repository.findFirstAvailableBookItem(isbn)
            .orElseThrow(() -> new IllegalStateException("No available copies for ISBN " + isbn));

        if (nextReservation != null && nextReservation.getMemberId().equals(memberId)) {
            repository.dequeueReservation(isbn);
            nextReservation.markCompleted();
            repository.updateReservation(nextReservation);
            member.getReservations().removeIf(r -> r.getReservationId().equals(nextReservation.getReservationId()));
        }

        bookItem.setStatus(BookItemStatus.LOANED);
        repository.updateBookItem(bookItem);

        Loan loan = new Loan(memberId, bookItem, loanPeriodDays);
        repository.saveLoan(loan);
        member.getLoans().add(loan);
        member.recordActivity();
        repository.updateMember(member);

        notificationService.notifyMember(memberId, "Checked out " + bookItem.getBook().getTitle()
            + " due on " + loan.getDueDate());
        return loan;
    }

    public double returnBook(String loanId) {
        Loan loan = repository.findLoan(loanId)
            .orElseThrow(() -> new IllegalArgumentException("Unknown loanId: " + loanId));
        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new IllegalStateException("Loan already closed");
        }

        loan.markReturned();
        repository.updateLoan(loan);

        Member member = repository.findMember(loan.getMemberId())
            .orElseThrow(() -> new IllegalStateException("Unknown member: " + loan.getMemberId()));
        member.recordActivity();

        BookItem bookItem = loan.getBookItem();
        bookItem.setStatus(BookItemStatus.AVAILABLE);
        repository.updateBookItem(bookItem);

        Reservation nextReservation = repository.peekNextReservation(bookItem.getBook().getIsbn()).orElse(null);
        if (nextReservation != null) {
            bookItem.setStatus(BookItemStatus.RESERVED);
            repository.updateBookItem(bookItem);
            notificationService.notifyMember(nextReservation.getMemberId(),
                "Book " + bookItem.getBook().getTitle() + " is now ready for pickup");
        }

        double fineAmount = fineCalculator.calculateFine(loan);
        if (fineAmount > 0) {
            Fine fine = new Fine(member.getMemberId(), loan.getLoanId(), fineAmount,
                "Overdue by " + loan.daysOverdue() + " days");
            repository.addFine(fine);
            member.getFines().add(fine);
            notificationService.notifyMember(member.getMemberId(),
                "Fine generated: $" + fineAmount + " for loan " + loan.getLoanId());
        }
        repository.updateMember(member);
        return fineAmount;
    }

    public void payFine(String memberId, String fineId, double amount) {
        Member member = repository.findMember(memberId)
            .orElseThrow(() -> new IllegalArgumentException("Unknown member: " + memberId));

        Fine fine = repository.findFinesByMember(memberId).stream()
            .filter(f -> f.getFineId().equals(fineId))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown fine: " + fineId));

        if (fine.getStatus() != FineStatus.UNPAID) {
            throw new IllegalStateException("Fine already settled");
        }
        if (Double.compare(amount, fine.getAmount()) < 0) {
            throw new IllegalArgumentException("Amount paid is less than fine");
        }

        fine.markPaid();
        repository.updateFine(fine);
        notificationService.notifyMember(memberId, "Fine " + fineId + " marked as paid");
    }

    public void cancelReservation(String memberId, String isbn) {
        Member member = repository.findMember(memberId)
            .orElseThrow(() -> new IllegalArgumentException("Unknown member: " + memberId));

        List<Reservation> reservationsToCancel = member.getReservations().stream()
            .filter(reservation -> reservation.getIsbn().equals(isbn) && reservation.getStatus() == ReservationStatus.WAITING)
            .collect(Collectors.toList());

        if (reservationsToCancel.isEmpty()) {
            throw new IllegalStateException("No active reservation to cancel");
        }

        reservationsToCancel.forEach(reservation -> {
            reservation.cancel();
            repository.updateReservation(reservation);
            member.getReservations().removeIf(r -> r.getReservationId().equals(reservation.getReservationId()));
        });

        repository.updateMember(member);
        notificationService.notifyMember(memberId, "Reservation canceled for ISBN " + isbn);
    }

    private Member requireActiveMember(String memberId) {
        Member member = repository.findMember(memberId)
            .orElseThrow(() -> new IllegalArgumentException("Unknown member: " + memberId));
        if (!member.isAccountActive()) {
            throw new IllegalStateException("Member account is inactive");
        }
        return member;
    }

    public Set<String> listOutstandingLoans(String memberId) {
        return repository.findLoansByMember(memberId).stream()
            .filter(loan -> loan.getStatus() == LoanStatus.ACTIVE)
            .map(Loan::getLoanId)
            .collect(Collectors.toSet());
    }

    public double outstandingFineForMember(String memberId) {
        return repository.findFinesByMember(memberId).stream()
            .filter(f -> f.getStatus() == FineStatus.UNPAID)
            .mapToDouble(Fine::getAmount)
            .sum();
    }
}












