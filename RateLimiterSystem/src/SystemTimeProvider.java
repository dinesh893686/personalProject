/**
 * Production-ready time provider delegating to {@link System#currentTimeMillis()}.
 */
public class SystemTimeProvider implements TimeProvider {

    @Override
    public long currentTimeMillis() {
        return System.currentTimeMillis();
    }
}


