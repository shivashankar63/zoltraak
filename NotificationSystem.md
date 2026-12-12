# LLD 9 — Notification System

## Problem
Design a service that sends notifications through multiple channels such as email and SMS. Notifications should be dispatched asynchronously, retried on temporary failures, and protected against duplicate work when the same business event is submitted more than once.

## Requirements implemented
- Support interchangeable notification channels.
- Submit notifications without blocking the caller until delivery completes.
- Track `PENDING`, `SENT` and `FAILED` status.
- Retry temporary errors with exponential backoff.
- Record attempt count and the last error.
- Use an idempotency key to avoid duplicate submissions within this process.

## Main classes
| Type | Responsibility |
|---|---|
| `Notification` | Message, recipient, channel, idempotency key and delivery state |
| `NotificationChannel` | Contract implemented by each delivery provider |
| `EmailChannel` / `SmsChannel` | Concrete channel adapters |
| `FlakyChannel` | Demonstration provider that fails temporarily |
| `NotificationSystem` | Registry, submission, deduplication, worker pool and retry orchestration |

## Design concepts
- **Strategy/adapter-style abstraction:** channel implementations satisfy `NotificationChannel`, so orchestration does not depend on a specific email or SMS SDK.
- **Asynchronous processing:** an executor separates the API submission path from actual delivery.
- **Retry with exponential backoff:** waits grow between attempts to avoid repeatedly hitting a failing provider at full speed.
- **Idempotency:** a stable event key makes duplicate submissions return the same notification object in this in-memory example.

## Typical flow
Business event → create notification request → register idempotency key → enqueue work → worker selects channel → send → update delivery status. Temporary failures retry; permanent/exhausted failures become `FAILED`.

## Important edge cases
- Unsupported channel name.
- Provider unavailable or times out.
- Worker interrupted during retry delay.
- Duplicate submission with the same idempotency key.
- Process crashes after provider delivery but before status is saved.

## Production considerations
The executor queue and maps in this file are in-memory and are lost on process restart. A production design would usually persist notification requests and use a durable queue/outbox pattern. It needs provider timeouts, bounded queues, dead-letter handling, delivery receipts, rate limits, user preferences, templates, unsubscribe rules, PII protection and metrics. Idempotency must be shared/durable. Exactly-once delivery cannot generally be guaranteed across an external provider boundary; design for at-least-once attempts with idempotent processing and reconciliation.

## Compile and run
```bash
javac NotificationSystem.java
java NotificationSystem
```
