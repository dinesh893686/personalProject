import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable representation of a task with priority and dependencies.
 */
public class Task implements Comparable<Task> {

    private final String id;
    private final int priority;
    private final List<String> dependsOn;

    public Task(String id, int priority, List<String> dependsOn) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.priority = priority;
        this.dependsOn = Collections.unmodifiableList(dependsOn == null ? List.of() : List.copyOf(dependsOn));
    }

    public String getId() {
        return id;
    }

    public int getPriority() {
        return priority;
    }

    public List<String> getDependsOn() {
        return dependsOn;
    }

    @Override
    public int compareTo(Task other) {
        int priorityDiff = Integer.compare(other.priority, this.priority); // higher priority first
        if (priorityDiff != 0) {
            return priorityDiff;
        }
        return this.id.compareTo(other.id); // tie-break lexicographically
    }

    @Override
    public String toString() {
        return "Task{" +
            "id='" + id + '\'' +
            ", priority=" + priority +
            ", dependsOn=" + dependsOn +
            '}';
    }
}


