import java.util.List;
import java.util.Set;

public class LibraryDemo {
    public static void main(String[] args) {
        LibraryRepository repository = new InMemoryLibraryRepository();
        FineCalculator fineCalculator = new DefaultFineCalculator(1.25, 1);
        NotificationService notificationService = new ConsoleNotificationService();
        Library library = new Library(repository, fineCalculator, notificationService, 5, 14, 20.0);

        Book designPatterns = new Book("978-0201633610", "Design Patterns", "Erich Gamma", "Software",
            Set.of("OOD", "Patterns", "Architecture"));
        Book cleanCode = new Book("978-0132350884", "Clean Code", "Robert Martin", "Software",
            Set.of("Programming", "Craftsmanship"));

        library.registerBook(designPatterns, 2, "RACK-A");
        library.registerBook(cleanCode, 1, "RACK-B");

        Member alice = new Member("mem-001", "Alice Smith", "alice@example.com");
        Member bob = new Member("mem-002", "Bob Johnson", "bob@example.com");
        library.addMember(alice);
        library.addMember(bob);

        List<Book> designResults = library.searchByTitle("design");
        System.out.println("Search results for 'design': " + designResults);

        Reservation reservation = library.reserveBook("978-0132350884", "mem-002");
        System.out.println("Reservation created: " + reservation);

        Loan loanAlice = library.checkoutBook("978-0132350884", "mem-001");
        System.out.println("Loan created for Alice: " + loanAlice);

        try {
            library.checkoutBook("978-0132350884", "mem-002");
        } catch (Exception ex) {
            System.out.println("Expected error while Bob tries to checkout: " + ex.getMessage());
        }

        double fineAmount = library.returnBook(loanAlice.getLoanId());
        System.out.println("Fine charged on return: " + fineAmount);

        Loan loanBob = library.checkoutBook("978-0132350884", "mem-002");
        System.out.println("Loan created for Bob: " + loanBob);

        Set<String> outstandingLoans = library.listOutstandingLoans("mem-002");
        System.out.println("Bob's outstanding loans: " + outstandingLoans);

        double outstandingFine = library.outstandingFineForMember("mem-002");
        System.out.println("Bob's outstanding fine: " + outstandingFine);
    }
}

