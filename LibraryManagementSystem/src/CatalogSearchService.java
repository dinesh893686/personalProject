import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

public class CatalogSearchService {
    private final LibraryRepository repository;

    public CatalogSearchService(LibraryRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Repository must be provided");
    }

    public List<Book> searchByTitle(String titleQuery) {
        String normalized = normalize(titleQuery);
        return repository.findAllBooks().stream()
            .filter(book -> normalize(book.getTitle()).contains(normalized))
            .collect(Collectors.toList());
    }

    public List<Book> searchByAuthor(String authorQuery) {
        String normalized = normalize(authorQuery);
        return repository.findAllBooks().stream()
            .filter(book -> normalize(book.getAuthor()).contains(normalized))
            .collect(Collectors.toList());
    }

    public List<Book> searchByCategory(String categoryQuery) {
        String normalized = normalize(categoryQuery);
        return repository.findAllBooks().stream()
            .filter(book -> normalize(book.getCategory()).contains(normalized))
            .collect(Collectors.toList());
    }

    public List<Book> searchByKeyword(String keywordQuery) {
        String normalized = normalize(keywordQuery);
        return repository.findAllBooks().stream()
            .filter(book -> book.getKeywords().stream()
                .map(this::normalize)
                .anyMatch(keyword -> keyword.contains(normalized)))
            .collect(Collectors.toList());
    }

    private String normalize(String input) {
        return input == null ? "" : input.toLowerCase(Locale.ROOT).trim();
    }
}

