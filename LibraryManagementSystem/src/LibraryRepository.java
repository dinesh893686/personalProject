import java.util.List;
import java.util.Optional;

public interface LibraryRepository {
    void saveBook(Book book);

    Optional<Book> findBookByIsbn(String isbn);

    List<Book> findAllBooks();

    void saveBookItem(BookItem bookItem);

    Optional<BookItem> findBookItemByBarcode(String barcode);

    List<BookItem> findBookItemsByIsbn(String isbn);

    Optional<BookItem> findFirstAvailableBookItem(String isbn);

    void updateBookItem(BookItem bookItem);

    void saveMember(Member member);

    Optional<Member> findMember(String memberId);

    void updateMember(Member member);

    void saveLoan(Loan loan);

    Optional<Loan> findLoan(String loanId);

    List<Loan> findLoansByMember(String memberId);

    void updateLoan(Loan loan);

    void enqueueReservation(Reservation reservation);

    Optional<Reservation> peekNextReservation(String isbn);

    Optional<Reservation> dequeueReservation(String isbn);

    void updateReservation(Reservation reservation);

    void addFine(Fine fine);

    List<Fine> findFinesByMember(String memberId);

    void updateFine(Fine fine);
}

