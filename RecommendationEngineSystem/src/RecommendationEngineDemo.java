import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Console-oriented demo that exercises the engine against the sample scenarios.
 * Designed to be run via {@code java RecommendationEngineDemo}.
 */
public class RecommendationEngineDemo {

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("      PRODUCT RECOMMENDATION ENGINE DEMO");
        System.out.println("==============================================\n");

        RecommendationEngine engine = buildSampleEngine();

        runScenario1(engine);
        runScenario2(engine);
        runScenario3(engine);

        System.out.println("\nAll demo scenarios executed successfully.");
    }

    private static RecommendationEngine buildSampleEngine() {
        Map<String, List<String>> coPurchase = new HashMap<>();
        coPurchase.put("A", Arrays.asList("B", "C"));
        coPurchase.put("B", Arrays.asList("A", "C", "D"));
        coPurchase.put("C", Arrays.asList("A", "B"));
        coPurchase.put("D", Arrays.asList("B"));
        coPurchase.put("E", Arrays.asList("F"));
        coPurchase.put("F", Arrays.asList("E"));

        CoPurchaseDataSource dataSource = new InMemoryCoPurchaseDataSource(coPurchase);
        RecommendationStrategy strategy = new FrequencyBasedRecommendationStrategy();

        return new RecommendationEngine(dataSource, strategy);
    }

    private static void runScenario1(RecommendationEngine engine) {
        System.out.println(">>> Scenario 1: Sample Input from Prompt");
        List<String> purchased = Arrays.asList("A", "B");
        List<String> recommendations = engine.recommend(purchased, 3);
        System.out.println("Purchased: " + purchased);
        System.out.println("Recommendations (Top 3): " + recommendations + "\n");
    }

    private static void runScenario2(RecommendationEngine engine) {
        System.out.println(">>> Scenario 2: Single Product Lookup");
        String product = "A";
        List<String> related = engine.getRecommendationsForProduct(product);
        System.out.println("Product: " + product);
        System.out.println("Co-purchased products: " + related + "\n");
    }

    private static void runScenario3(RecommendationEngine engine) {
        System.out.println(">>> Scenario 3: Edge Case (Disjoint Clusters)");
        List<String> purchased = Arrays.asList("E");
        List<String> recommendations = engine.recommend(purchased, 5);
        System.out.println("Purchased: " + purchased);
        System.out.println("Recommendations (Top 5): " + recommendations + "\n");
    }
}


