package agent;

import java.util.concurrent.atomic.AtomicLong;

public class QueryCounter {

    private static final AtomicLong TOTAL = new AtomicLong();

    public static void increment() {
        long count = TOTAL.incrementAndGet();
        System.out.println("[agent] sql #" + count);
    }
}
