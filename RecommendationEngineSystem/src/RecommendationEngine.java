import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Facade orchestrating co-purchase lookups, scoring, filtering, and ranking.
 * Instances are immutable and thread-safe as long as their collaborators are.
 */
public class RecommendationEngine {

    private final CoPurchaseDataSource dataSource;
    private final RecommendationStrategy strategy;

    /**
     * Constructs a recommendation engine with explicit dependencies.
     *
     * @param dataSource source of co-purchase information (must be non-null).
     * @param strategy   scoring strategy (must be non-null).
     */
    public RecommendationEngine(CoPurchaseDataSource dataSource,
                                RecommendationStrategy strategy) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource must not be null");
        this.strategy = Objects.requireNonNull(strategy, "strategy must not be null");
    }

    /**
     * Returns the co-purchased products for a single product id.
     *
     * @param productId product to query.
     * @return list of related products (never null).
     */
    public List<String> getRecommendationsForProduct(String productId) {
        if (productId == null) {
            return Collections.emptyList();
        }
        return dataSource.getCoPurchasedProducts(productId);
    }

    /**
     * Computes the top {@code topN} recommendations for the provided purchased products.
     *
     * @param purchasedProducts products bought by the user.
     * @param topN               maximum number of recommendations desired.
     * @return ranked list of product ids (size <= topN).
     */
    public List<String> recommend(List<String> purchasedProducts, int topN) {
        if (purchasedProducts == null || purchasedProducts.isEmpty() || topN <= 0) {
            return Collections.emptyList();
        }

        // Ensure topN is non-negative and sanitize input duplicates while preserving determinism.
        List<String> normalizedPurchased = new ArrayList<>(purchasedProducts);
        Set<String> purchasedSet = new HashSet<>(normalizedPurchased);

        Map<String, Double> rawScores = strategy.scoreRecommendations(normalizedPurchased, dataSource);

        // Filter out products already purchased and remove zero/negative scores if any.
        List<Map.Entry<String, Double>> filteredCandidates = rawScores.entrySet().stream()
            .filter(entry -> entry.getValue() != null && entry.getValue() > 0.0d)
            .filter(entry -> !purchasedSet.contains(entry.getKey()))
            .collect(Collectors.toList());

        // Sort by score desc, then product id asc for determinism.
        filteredCandidates.sort(Comparator
            .comparing(Map.Entry<String, Double>::getValue, Comparator.reverseOrder())
            .thenComparing(Map.Entry::getKey));

        // Truncate to topN and project to product ids.
        return filteredCandidates.stream()
            .limit(topN)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
}


