import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Book {
    private final String isbn;
    private final String title;
    private final String author;
    private final String category;
    private final Set<String> keywords = new HashSet<>();

    public Book(String isbn, String title, String author, String category, Set<String> keywords) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN must be provided");
        }
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
        if (keywords != null) {
            this.keywords.addAll(keywords);
        }
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getCategory() {
        return category;
    }

    public Set<String> getKeywords() {
        return Collections.unmodifiableSet(keywords);
    }

    @Override
    public String toString() {
        return "Book{" +
            "isbn='" + isbn + '\'' +
            ", title='" + title + '\'' +
            ", author='" + author + '\'' +
            ", category='" + category + '\'' +
            '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return isbn.equals(book.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }
}












