import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Minimal unit-style test harness relying on Java assertions.
 * Run with {@code java RecommendationEngineTest}. Use {@code -ea} to enable assertions.
 */
public class RecommendationEngineTest {

    public static void main(String[] args) {
        System.out.println("Running RecommendationEngine tests...");
        RecommendationEngineTest test = new RecommendationEngineTest();
        test.testCase1();
        test.testCase2();
        test.testCase3();
        test.testDeterministicOrdering();
        test.testMissingProductGracefully();
        System.out.println("All RecommendationEngine tests passed.");
    }

    private RecommendationEngine buildEngine(Map<String, List<String>> data) {
        return new RecommendationEngine(
            new InMemoryCoPurchaseDataSource(data),
            new FrequencyBasedRecommendationStrategy()
        );
    }

    /**
     * Test Case 1 from the prompt.
     */
    public void testCase1() {
        Map<String, List<String>> data = new HashMap<>();
        data.put("A", Arrays.asList("B", "C"));
        data.put("B", Arrays.asList("A", "C", "D"));
        data.put("C", Arrays.asList("A", "B"));
        data.put("D", Arrays.asList("B"));

        RecommendationEngine engine = buildEngine(data);
        List<String> recommendations = engine.recommend(Arrays.asList("A", "B"), 3);
        assert recommendations.equals(Arrays.asList("C", "D")) : "Expected [C, D], got " + recommendations;
    }

    /**
     * Test Case 2 from the prompt.
     */
    public void testCase2() {
        Map<String, List<String>> data = new HashMap<>();
        data.put("P1", Arrays.asList("P2", "P3"));
        data.put("P2", Arrays.asList("P1", "P4", "P5"));
        data.put("P3", Arrays.asList("P1", "P5"));
        data.put("P5", Arrays.asList("P2", "P3"));

        RecommendationEngine engine = buildEngine(data);
        List<String> recommendations = engine.recommend(Arrays.asList("P1", "P5"), 2);
        assert recommendations.equals(Arrays.asList("P2", "P3")) : "Expected [P2, P3], got " + recommendations;
    }

    /**
     * Test Case 3 (edge case) from the prompt.
     */
    public void testCase3() {
        Map<String, List<String>> data = new HashMap<>();
        data.put("A", Collections.singletonList("B"));
        data.put("B", Collections.singletonList("A"));
        data.put("C", Collections.singletonList("D"));
        data.put("D", Collections.singletonList("C"));

        RecommendationEngine engine = buildEngine(data);
        List<String> recommendations = engine.recommend(Arrays.asList("A", "C"), 3);
        assert recommendations.equals(Arrays.asList("B", "D")) : "Expected [B, D], got " + recommendations;
    }

    /**
     * Ensures deterministic ordering when frequencies tie.
     */
    public void testDeterministicOrdering() {
        Map<String, List<String>> data = new HashMap<>();
        data.put("X", Arrays.asList("P2", "P3"));
        data.put("Y", Arrays.asList("P3", "P2"));

        RecommendationEngine engine = buildEngine(data);
        List<String> recommendations = engine.recommend(Arrays.asList("X", "Y"), 5);
        assert recommendations.equals(Arrays.asList("P2", "P3")) : "Expected lexicographic order [P2, P3], got " + recommendations;
    }

    /**
     * Verifies that missing products do not cause exceptions.
     */
    public void testMissingProductGracefully() {
        Map<String, List<String>> data = new HashMap<>();
        data.put("A", Arrays.asList("B", "C"));

        RecommendationEngine engine = buildEngine(data);
        List<String> recommendations = engine.recommend(Collections.singletonList("Z"), 5);
        assert recommendations.isEmpty() : "Expected empty recommendations for unknown product, got " + recommendations;
    }
}


