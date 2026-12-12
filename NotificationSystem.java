import java.util.*;
import java.util.concurrent.*;

/**
 * LLD QUESTION 9: NOTIFICATION SYSTEM
 * Java 17+. Compile: javac NotificationSystem.java | Run: java NotificationSystem
 * Demonstrates channel abstraction, async dispatch, retries and idempotency.
 */
public class NotificationSystem implements AutoCloseable {
    enum NotificationStatus { PENDING, SENT, FAILED }

    static final class Notification {
        final String id = UUID.randomUUID().toString();
        final String idempotencyKey;
        final String recipient;
        final String message;
        final String channelName;
        volatile NotificationStatus status = NotificationStatus.PENDING;
        volatile String lastError;
        volatile int attempts;

        Notification(String key, String recipient, String message, String channelName) {
            this.idempotencyKey = requireText(key, "Idempotency key");
            this.recipient = requireText(recipient, "Recipient");
            this.message = requireText(message, "Message");
            this.channelName = requireText(channelName, "Channel name");
        }
        private static String requireText(String value, String field) {
            if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required");
            return value;
        }
    }

    interface NotificationChannel {
        String name();
        void send(Notification notification) throws Exception;
    }

    static final class EmailChannel implements NotificationChannel {
        public String name() { return "EMAIL"; }
        public void send(Notification n) {
            System.out.println("[EMAIL] To " + n.recipient + ": " + n.message);
        }
    }

    static final class SmsChannel implements NotificationChannel {
        public String name() { return "SMS"; }
        public void send(Notification n) {
            System.out.println("[SMS] To " + n.recipient + ": " + n.message);
        }
    }

    /** Useful to demonstrate temporary provider failure and retry behaviour. */
    static final class FlakyChannel implements NotificationChannel {
        private int failuresRemaining;
        FlakyChannel(int failuresBeforeSuccess) { this.failuresRemaining = failuresBeforeSuccess; }
        public String name() { return "FLAKY"; }
        public synchronized void send(Notification n) throws Exception {
            if (failuresRemaining-- > 0) throw new Exception("Temporary provider outage");
            System.out.println("[FLAKY] Delivered to " + n.recipient + ": " + n.message);
        }
    }

    private final Map<String, NotificationChannel> channels = new ConcurrentHashMap<>();
    private final Map<String, Notification> notificationsByIdempotencyKey = new ConcurrentHashMap<>();
    private final ExecutorService workers;
    private final int maxAttempts;

    public NotificationSystem(int workerCount, int maxAttempts, List<NotificationChannel> configuredChannels) {
        if (workerCount <= 0 || maxAttempts <= 0) throw new IllegalArgumentException("Worker/attempt count must be positive");
        this.workers = Executors.newFixedThreadPool(workerCount);
        this.maxAttempts = maxAttempts;
        for (NotificationChannel channel : configuredChannels) {
            if (channels.putIfAbsent(channel.name(), channel) != null)
                throw new IllegalArgumentException("Duplicate notification channel: " + channel.name());
        }
    }

    /**
     * Idempotency key prevents the same business event from creating duplicate work
     * inside this process. A persistent system stores this key with a unique constraint.
     */
    public Notification submit(String idempotencyKey, String recipient, String message, String channelName) {
        Notification candidate = new Notification(idempotencyKey, recipient, message, channelName);
        Notification existing = notificationsByIdempotencyKey.putIfAbsent(idempotencyKey, candidate);
        if (existing != null) return existing;
        workers.submit(() -> deliver(candidate));
        return candidate;
    }

    public Notification findByIdempotencyKey(String key) {
        return notificationsByIdempotencyKey.get(key);
    }

    private void deliver(Notification notification) {
        NotificationChannel channel = channels.get(notification.channelName);
        if (channel == null) {
            notification.lastError = "Unsupported channel: " + notification.channelName;
            notification.status = NotificationStatus.FAILED;
            return;
        }

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            notification.attempts = attempt;
            try {
                channel.send(notification);
                notification.status = NotificationStatus.SENT;
                notification.lastError = null;
                return;
            } catch (Exception error) {
                notification.lastError = error.getMessage();
                if (attempt < maxAttempts) {
                    try {
                        long delayMillis = Math.min(8_000L, 250L * (1L << (attempt - 1)));
                        Thread.sleep(delayMillis); // exponential backoff for this teaching example
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        notification.lastError = "Delivery interrupted";
                        break;
                    }
                }
            }
        }
        notification.status = NotificationStatus.FAILED;
    }

    @Override
    public void close() {
        workers.shutdown();
        try {
            if (!workers.awaitTermination(10, TimeUnit.SECONDS)) workers.shutdownNow();
        } catch (InterruptedException e) {
            workers.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        try (NotificationSystem service = new NotificationSystem(3, 3,
                List.of(new EmailChannel(), new SmsChannel(), new FlakyChannel(2)))) {
            Notification email = service.submit("ORDER-100:EMAIL", "customer@example.com",
                    "Your order has shipped", "EMAIL");
            Notification sms = service.submit("ORDER-100:SMS", "+919876543210",
                    "Your order has shipped", "SMS");
            Notification flaky = service.submit("ORDER-101:FLAKY", "user-101",
                    "This message will retry", "FLAKY");

            // Demonstration wait only. Production callers query durable status asynchronously.
            Thread.sleep(2_000);
            for (Notification n : List.of(email, sms, flaky))
                System.out.println(n.channelName + " status=" + n.status + ", attempts=" + n.attempts);

            // Duplicate submission returns the existing notification, not a second send.
            Notification duplicate = service.submit("ORDER-100:EMAIL", "customer@example.com",
                    "Duplicate event", "EMAIL");
            System.out.println("Duplicate reused existing notification: " + (duplicate == email));
        }
    }
}
