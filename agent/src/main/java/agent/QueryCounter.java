package agent;

public class QueryCounter {

    private static final ThreadLocal<long[]> CURRENT = new ThreadLocal<>();

    public static void start() {
        CURRENT.set(new long[1]);
    }

    public static void increment() {
        long[] count = CURRENT.get();
        if (count != null) {
            count[0]++;
        }
    }

    public static void finish(String method, String uri, long startNanos) {
        long[] count = CURRENT.get();
        CURRENT.remove();
        if (count == null) {
            return;
        }
        long millis = (System.nanoTime() - startNanos) / 1_000_000;
        System.out.printf("[agent] %s %s  %d queries  %d ms%n", method, uri, count[0], millis);
    }
}
