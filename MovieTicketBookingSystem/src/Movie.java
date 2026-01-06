// import Objects utility to enforce null checks on constructor inputs.
import java.util.Objects;

// Movie represents metadata about a film that can be scheduled for shows.
public class Movie {
    // movieId uniquely identifies the movie across theaters.
    private final String movieId;
    // title stores the display name of the movie.
    private final String title;
    // durationMinutes captures the runtime for scheduling purposes.
    private final int durationMinutes;
    // genre keeps track of the movie category (e.g., Sci-Fi, Drama).
    private final String genre;

    // Constructor wires all immutable fields during object creation.
    public Movie(String movieId, String title, int durationMinutes, String genre) {
        // Guard against missing identifiers to maintain data integrity.
        if (movieId == null || movieId.isBlank()) {
            throw new IllegalArgumentException("Movie id is mandatory");
        }
        // Assign the validated movie id.
        this.movieId = movieId;
        // Ensure the title is not null and store it.
        this.title = Objects.requireNonNull(title, "Title must be provided");
        // Store the runtime in minutes for show planning.
        this.durationMinutes = durationMinutes;
        // Persist the optional genre information.
        this.genre = genre;
    }

    // getMovieId exposes the unique movie identifier.
    public String getMovieId() {
        return movieId;
    }

    // getTitle returns the display title.
    public String getTitle() {
        return title;
    }

    // getDurationMinutes reports how long the movie runs.
    public int getDurationMinutes() {
        return durationMinutes;
    }

    // getGenre provides the movie genre label.
    public String getGenre() {
        return genre;
    }

    // toString makes logging the movie object more readable.
    @Override
    public String toString() {
        return "Movie{" +
            "movieId='" + movieId + '\'' +
            ", title='" + title + '\'' +
            ", durationMinutes=" + durationMinutes +
            ", genre='" + genre + '\'' +
            '}';
    }
}

