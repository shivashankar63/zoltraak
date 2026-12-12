import java.util.*;

/**
 * LLD QUESTION 8: RATE LIMITER — TOKEN BUCKET
 * Java 17+. Compile: javac RateLimiter.java | Run: java RateLimiter
 * Allows bursts up to bucket capacity and gradually refills tokens over time.
 */
public class RateLimiter {
    interface RateLimitingAlgorithm {
        boolean allowRequest(String clientId);
    }

    static final class Bucket {
        double tokens;
        long lastRefillNanos;
        Bucket(double capacity, long now) { tokens = capacity; lastRefillNanos = now; }
    }

    static final class TokenBucketRateLimiter implements RateLimitingAlgorithm {
        private final double capacity;
        private final double refillTokensPerSecond;
        private final Map<String, Bucket> buckets = new HashMap<>();

        TokenBucketRateLimiter(double capacity, double refillTokensPerSecond) {
            if (capacity < 1 || refillTokensPerSecond <= 0)
                throw new IllegalArgumentException("Capacity must be >= 1 and refill rate > 0");
            this.capacity = capacity;
            this.refillTokensPerSecond = refillTokensPerSecond;
        }

        /** One synchronized critical section protects bucket creation, refill and token consumption. */
        @Override
        public synchronized boolean allowRequest(String clientId) {
            if (clientId == null || clientId.isBlank()) throw new IllegalArgumentException("Client ID required");
            long now = System.nanoTime();
            Bucket bucket = buckets.computeIfAbsent(clientId, ignored -> new Bucket(capacity, now));

            double elapsedSeconds = (now - bucket.lastRefillNanos) / 1_000_000_000.0;
            if (elapsedSeconds > 0) {
                bucket.tokens = Math.min(capacity,
                        bucket.tokens + elapsedSeconds * refillTokensPerSecond);
                bucket.lastRefillNanos = now;
            }

            if (bucket.tokens < 1.0) return false;
            bucket.tokens -= 1.0;
            return true;
        }

        synchronized int trackedClientCount() { return buckets.size(); }
    }

    public static void main(String[] args) throws InterruptedException {
        // A client may send a burst of 4 requests; 1 token is replenished every second.
        RateLimitingAlgorithm limiter = new TokenBucketRateLimiter(4, 1.0);
        String client = "user-42";

        for (int i = 1; i <= 6; i++)
            System.out.println("Immediate request " + i + " allowed: " + limiter.allowRequest(client));

        Thread.sleep(1100);
        System.out.println("Request after waiting allowed: " + limiter.allowRequest(client));
    }
}
