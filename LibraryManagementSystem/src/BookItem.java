import java.util.Objects;

public class BookItem {
    private final String barcode;
    private final Book book;
    private final String rackLocation;
    private BookItemStatus status = BookItemStatus.AVAILABLE;

    public BookItem(String barcode, Book book, String rackLocation) {
        if (barcode == null || barcode.isBlank()) {
            throw new IllegalArgumentException("Barcode must be provided");
        }
        this.barcode = barcode;
        this.book = Objects.requireNonNull(book, "Book must be provided");
        this.rackLocation = rackLocation;
    }

    public String getBarcode() {
        return barcode;
    }

    public Book getBook() {
        return book;
    }

    public String getRackLocation() {
        return rackLocation;
    }

    public BookItemStatus getStatus() {
        return status;
    }

    public void setStatus(BookItemStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "BookItem{" +
            "barcode='" + barcode + '\'' +
            ", book=" + book +
            ", rackLocation='" + rackLocation + '\'' +
            ", status=" + status +
            '}';
    }
}












