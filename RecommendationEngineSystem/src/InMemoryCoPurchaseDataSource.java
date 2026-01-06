import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple thread-safe in-memory implementation backed by a {@link ConcurrentHashMap}.
 * Designed for demos and tests where dataset fits in memory.
 */
public class InMemoryCoPurchaseDataSource implements CoPurchaseDataSource {

    /**
     * Internal store: productId -> immutable list of co-purchased productIds.
     */
    private final Map<String, List<String>> coPurchaseMap;

    /**
     * Builds the data source from a user-provided map. The constructor defensively copies
     * values to protect the internal store from accidental mutation.
     *
     * @param rawData mapping of product ids to lists of co-purchased product ids.
     */
    public InMemoryCoPurchaseDataSource(Map<String, List<String>> rawData) {
        this.coPurchaseMap = new ConcurrentHashMap<>();
        for (Map.Entry<String, List<String>> entry : rawData.entrySet()) {
            List<String> immutableCopy = Collections.unmodifiableList(new ArrayList<>(entry.getValue()));
            this.coPurchaseMap.put(entry.getKey(), immutableCopy);
        }
    }

    @Override
    public List<String> getCoPurchasedProducts(String productId) {
        return coPurchaseMap.getOrDefault(productId, Collections.emptyList());
    }
}


