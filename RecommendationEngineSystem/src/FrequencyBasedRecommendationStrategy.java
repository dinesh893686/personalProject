import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Default recommendation strategy that scores candidates by pure frequency.
 * Each occurrence of a candidate in co-purchase lists increments its score by 1.
 * Scores are stored as {@code Double} to align with the strategy interface and
 * ease future transitions to weighted strategies.
 */
public class FrequencyBasedRecommendationStrategy implements RecommendationStrategy {

    @Override
    public Map<String, Double> scoreRecommendations(List<String> purchasedProducts,
                                                     CoPurchaseDataSource dataSource) {
        Map<String, Double> scoreByProduct = new HashMap<>();
        for (String purchased : purchasedProducts) {
            List<String> related = dataSource.getCoPurchasedProducts(purchased);
            for (String candidate : related) {
                scoreByProduct.merge(candidate, 1.0d, Double::sum);
            }
        }
        return scoreByProduct;
    }
}


