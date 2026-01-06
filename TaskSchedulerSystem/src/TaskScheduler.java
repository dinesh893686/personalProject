import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

/**
 * Schedules tasks respecting dependencies and prioritizing higher priorities first.
 * Implementation uses a variation of Kahn's algorithm (topological sort) with a max-priority queue.
 */
public class TaskScheduler {

    /**
     * Computes the execution order of the provided tasks.
     *
     * @param tasks list of tasks with identifiers, priorities, and dependencies.
     * @return ordered list of task ids.
     * @throws IllegalArgumentException if dependencies reference unknown tasks or if a cycle is detected.
     */
    public List<String> schedule(List<Task> tasks) {
        Map<String, Task> taskById = new HashMap<>();
        for (Task task : tasks) {
            if (taskById.put(task.getId(), task) != null) {
                throw new IllegalArgumentException("Duplicate task id: " + task.getId());
            }
        }

        Map<String, List<String>> adjacency = new HashMap<>();
        Map<String, Integer> indegree = new HashMap<>();
        for (Task task : tasks) {
            adjacency.computeIfAbsent(task.getId(), k -> new ArrayList<>());
            indegree.putIfAbsent(task.getId(), 0);
        }

        for (Task task : tasks) {
            for (String dependencyId : new HashSet<>(task.getDependsOn())) {
                if (!taskById.containsKey(dependencyId)) {
                    throw new IllegalArgumentException("Task " + task.getId() +
                        " depends on unknown task " + dependencyId);
                }
                adjacency.get(dependencyId).add(task.getId());
                indegree.merge(task.getId(), 1, Integer::sum);
            }
        }

        PriorityQueue<Task> readyQueue = new PriorityQueue<>();
        for (Task task : tasks) {
            if (indegree.get(task.getId()) == 0) {
                readyQueue.offer(task);
            }
        }

        List<String> executionOrder = new ArrayList<>();
        while (!readyQueue.isEmpty()) {
            Task current = readyQueue.poll();
            executionOrder.add(current.getId());

            for (String dependentId : adjacency.getOrDefault(current.getId(), List.of())) {
                int remaining = indegree.merge(dependentId, -1, Integer::sum);
                if (remaining == 0) {
                    readyQueue.offer(taskById.get(dependentId));
                }
            }
        }

        if (executionOrder.size() != tasks.size()) {
            throw new IllegalStateException("Cycle detected in task dependencies. Unable to schedule all tasks.");
        }

        return executionOrder;
    }
}


