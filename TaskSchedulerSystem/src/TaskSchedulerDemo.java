import java.util.Arrays;
import java.util.List;

/**
 * Demonstrates the task scheduler with sample scenarios.
 */
public class TaskSchedulerDemo {

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("           TASK SCHEDULER DEMO");
        System.out.println("==============================================\n");

        TaskScheduler scheduler = new TaskScheduler();

        runScenarioBasic(scheduler);
        runScenarioPriority(scheduler);
        runScenarioComplex(scheduler);

        System.out.println("\nAll demo scenarios completed.");
    }

    private static void runScenarioBasic(TaskScheduler scheduler) {
        System.out.println(">>> Scenario 1: Simple chain A -> B -> C");
        List<Task> tasks = List.of(
            new Task("A", 1, List.of()),
            new Task("B", 2, List.of("A")),
            new Task("C", 3, List.of("B"))
        );
        System.out.println("Execution order: " + scheduler.schedule(tasks));
        System.out.println();
    }

    private static void runScenarioPriority(TaskScheduler scheduler) {
        System.out.println(">>> Scenario 2: Priority tie-breaking");
        List<Task> tasks = List.of(
            new Task("A", 1, List.of()),
            new Task("B", 5, List.of("A")),
            new Task("C", 5, List.of("A")), // same priority as B, lexicographic tie-break
            new Task("D", 2, List.of("B", "C"))
        );
        System.out.println("Execution order: " + scheduler.schedule(tasks));
        System.out.println();
    }

    private static void runScenarioComplex(TaskScheduler scheduler) {
        System.out.println(">>> Scenario 3: Complex graph");
        List<Task> tasks = List.of(
            new Task("FetchData", 4, List.of()),
            new Task("CleanData", 3, List.of("FetchData")),
            new Task("TrainModel", 5, List.of("CleanData")),
            new Task("GenerateReport", 2, List.of("TrainModel")),
            new Task("NotifyStakeholders", 1, List.of("GenerateReport")),
            new Task("ArchiveData", 3, List.of("CleanData")),
            new Task("Backup", 4, List.of("FetchData"))
        );
        System.out.println("Execution order: " + scheduler.schedule(tasks));
        System.out.println();
    }
}


