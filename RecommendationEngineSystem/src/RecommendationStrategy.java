import java.util.List;
import java.util.Map;

/**
 * Defines the contract for scoring recommendation candidates.
 * Implementations can compute frequency counts, weighted scores, popularity adjustments, etc.
 */
public interface RecommendationStrategy {

    /**
     * Computes raw scores for recommendation candidates given the purchased products.
     * Implementations MUST:
     *  - Include duplicates if the same candidate is suggested by multiple products.
     *  - Leave filtering (e.g., excluding purchased products, limiting topN) to the engine.
     *  - Return an empty map when no recommendations exist.
     *
     * @param purchasedProducts products purchased by the user.
     * @param dataSource        source for co-purchase lookups.
     * @return map of candidate product id -> score (higher is better).
     */
    Map<String, Double> scoreRecommendations(List<String> purchasedProducts, CoPurchaseDataSource dataSource);
}


