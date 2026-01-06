import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryLibraryRepository implements LibraryRepository {
    private final Map<String, Book> booksByIsbn = new ConcurrentHashMap<>();
    private final Map<String, BookItem> bookItemsByBarcode = new ConcurrentHashMap<>();
    private final Map<String, List<BookItem>> bookItemsByIsbn = new ConcurrentHashMap<>();
    private final Map<String, Member> membersById = new ConcurrentHashMap<>();
    private final Map<String, Loan> loansById = new ConcurrentHashMap<>();
    private final Map<String, List<Loan>> loansByMember = new ConcurrentHashMap<>();
    private final Map<String, Queue<Reservation>> reservationsByIsbn = new ConcurrentHashMap<>();
    private final Map<String, List<Fine>> finesByMember = new ConcurrentHashMap<>();

    @Override
    public void saveBook(Book book) {
        booksByIsbn.put(book.getIsbn(), book);
    }

    @Override
    public Optional<Book> findBookByIsbn(String isbn) {
        return Optional.ofNullable(booksByIsbn.get(isbn));
    }

    @Override
    public List<Book> findAllBooks() {
        return new ArrayList<>(booksByIsbn.values());
    }

    @Override
    public void saveBookItem(BookItem bookItem) {
        bookItemsByBarcode.put(bookItem.getBarcode(), bookItem);
        bookItemsByIsbn.computeIfAbsent(bookItem.getBook().getIsbn(), key -> new ArrayList<>()).add(bookItem);
    }

    @Override
    public Optional<BookItem> findBookItemByBarcode(String barcode) {
        return Optional.ofNullable(bookItemsByBarcode.get(barcode));
    }

    @Override
    public List<BookItem> findBookItemsByIsbn(String isbn) {
        return new ArrayList<>(bookItemsByIsbn.getOrDefault(isbn, List.of()));
    }

    @Override
    public Optional<BookItem> findFirstAvailableBookItem(String isbn) {
        return bookItemsByIsbn.getOrDefault(isbn, List.of()).stream()
            .filter(item -> item.getStatus() == BookItemStatus.AVAILABLE)
            .findFirst();
    }

    @Override
    public void updateBookItem(BookItem bookItem) {
        bookItemsByBarcode.put(bookItem.getBarcode(), bookItem);
    }

    @Override
    public void saveMember(Member member) {
        membersById.put(member.getMemberId(), member);
    }

    @Override
    public Optional<Member> findMember(String memberId) {
        return Optional.ofNullable(membersById.get(memberId));
    }

    @Override
    public void updateMember(Member member) {
        membersById.put(member.getMemberId(), member);
    }

    @Override
    public void saveLoan(Loan loan) {
        loansById.put(loan.getLoanId(), loan);
        loansByMember.computeIfAbsent(loan.getMemberId(), key -> new ArrayList<>()).add(loan);
    }

    @Override
    public Optional<Loan> findLoan(String loanId) {
        return Optional.ofNullable(loansById.get(loanId));
    }

    @Override
    public List<Loan> findLoansByMember(String memberId) {
        return new ArrayList<>(loansByMember.getOrDefault(memberId, List.of()));
    }

    @Override
    public void updateLoan(Loan loan) {
        loansById.put(loan.getLoanId(), loan);
    }

    @Override
    public void enqueueReservation(Reservation reservation) {
        reservationsByIsbn.computeIfAbsent(reservation.getIsbn(), key -> new LinkedList<>()).offer(reservation);
    }

    @Override
    public Optional<Reservation> peekNextReservation(String isbn) {
        return Optional.ofNullable(reservationsByIsbn.getOrDefault(isbn, new LinkedList<>()).peek());
    }

    @Override
    public Optional<Reservation> dequeueReservation(String isbn) {
        Queue<Reservation> queue = reservationsByIsbn.get(isbn);
        if (queue == null) {
            return Optional.empty();
        }
        Reservation reservation = queue.poll();
        return Optional.ofNullable(reservation);
    }

    @Override
    public void updateReservation(Reservation reservation) {
        // No-op for in-memory since objects are stored by reference.
    }

    @Override
    public void addFine(Fine fine) {
        finesByMember.computeIfAbsent(fine.getMemberId(), key -> new ArrayList<>()).add(fine);
    }

    @Override
    public List<Fine> findFinesByMember(String memberId) {
        return new ArrayList<>(finesByMember.getOrDefault(memberId, List.of()));
    }

    @Override
    public void updateFine(Fine fine) {
        List<Fine> fines = finesByMember.get(fine.getMemberId());
        if (fines == null) {
            return;
        }
        for (int i = 0; i < fines.size(); i++) {
            if (fines.get(i).getFineId().equals(fine.getFineId())) {
                fines.set(i, fine);
                return;
            }
        }
    }
}












