import java.util.List;

/**
 * Assertion-based unit tests for the task scheduler.
 * Run using {@code java -ea TaskSchedulerTest}.
 */
public class TaskSchedulerTest {

    public static void main(String[] args) {
        System.out.println("Running TaskScheduler tests...");
        TaskSchedulerTest test = new TaskSchedulerTest();
        test.testSimpleChain();
        test.testPriorityTieBreak();
        test.testComplexGraph();
        test.testCycleDetection();
        System.out.println("All TaskScheduler tests passed.");
    }

    public void testSimpleChain() {
        TaskScheduler scheduler = new TaskScheduler();
        List<Task> tasks = List.of(
            new Task("A", 1, List.of()),
            new Task("B", 2, List.of("A")),
            new Task("C", 3, List.of("B"))
        );
        List<String> order = scheduler.schedule(tasks);
        assert order.equals(List.of("A", "B", "C")) : "Expected A -> B -> C, got " + order;
    }

    public void testPriorityTieBreak() {
        TaskScheduler scheduler = new TaskScheduler();
        List<Task> tasks = List.of(
            new Task("A", 1, List.of()),
            new Task("B", 5, List.of("A")),
            new Task("C", 5, List.of("A")),
            new Task("D", 2, List.of("B", "C"))
        );
        List<String> order = scheduler.schedule(tasks);
        assert order.equals(List.of("A", "B", "C", "D")) :
            "Expected lexicographic tie-break between B and C, got " + order;
    }

    public void testComplexGraph() {
        TaskScheduler scheduler = new TaskScheduler();
        List<Task> tasks = List.of(
            new Task("FetchData", 4, List.of()),
            new Task("CleanData", 3, List.of("FetchData")),
            new Task("TrainModel", 5, List.of("CleanData")),
            new Task("GenerateReport", 2, List.of("TrainModel")),
            new Task("NotifyStakeholders", 1, List.of("GenerateReport")),
            new Task("ArchiveData", 3, List.of("CleanData")),
            new Task("Backup", 4, List.of("FetchData"))
        );
        List<String> order = scheduler.schedule(tasks);

        int indexFetch = order.indexOf("FetchData");
        int indexClean = order.indexOf("CleanData");
        int indexTrain = order.indexOf("TrainModel");
        int indexArchive = order.indexOf("ArchiveData");
        int indexBackup = order.indexOf("Backup");

        assert indexFetch < indexClean : "FetchData must come before CleanData";
        assert indexClean < indexTrain : "CleanData must come before TrainModel";
        assert indexTrain < order.indexOf("GenerateReport") : "TrainModel must precede GenerateReport";
        assert indexClean < indexArchive : "CleanData must precede ArchiveData";
        assert indexFetch < indexBackup : "FetchData must precede Backup";
    }

    public void testCycleDetection() {
        TaskScheduler scheduler = new TaskScheduler();
        List<Task> tasks = List.of(
            new Task("A", 1, List.of("C")),
            new Task("B", 2, List.of("A")),
            new Task("C", 3, List.of("B"))
        );
        boolean threw = false;
        try {
            scheduler.schedule(tasks);
        } catch (IllegalStateException expected) {
            threw = true;
        }
        assert threw : "Expected cycle detection to throw IllegalStateException";
    }
}


