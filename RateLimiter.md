# LLD 8 — Rate Limiter (Token Bucket)

## Problem
Limit how frequently a client can call an API. For example, allow a burst of four requests and replenish one token per second.

## Requirements implemented
- Track rate-limit state separately for each client ID.
- Configure bucket capacity and refill rate.
- Consume one token for each accepted request.
- Reject a request when fewer than one token is available.
- Refill tokens based on elapsed monotonic time.

## Main classes
| Type | Responsibility |
|---|---|
| `RateLimitingAlgorithm` | Common contract so algorithms can be swapped |
| `Bucket` | Token count and last refill timestamp for one client |
| `TokenBucketRateLimiter` | Creates buckets, refills tokens and admits/rejects requests |

## Token Bucket algorithm
- A bucket starts full, with `capacity` tokens.
- Each accepted request consumes one token.
- For elapsed time `t`, refill by `t × refillRate` tokens.
- Never allow the token count to exceed capacity.
- Reject a request if fewer than one token is available.

This permits short bursts while controlling the long-term average request rate.

## Design concepts
- **Interface-based design:** other algorithms (fixed window, sliding window, leaky bucket) can implement `RateLimitingAlgorithm`.
- **Per-client state:** a map separates one caller's limit from another caller's limit.
- **Monotonic time:** `System.nanoTime()` measures elapsed time without being affected by wall-clock adjustments.
- **Atomic update:** synchronized admission prevents multiple local threads from consuming the same token.

## Important edge cases
- Invalid capacity or refill rate.
- Missing client ID.
- Large idle period: bucket must cap at full capacity.
- Concurrent requests for one client.
- Large number of clients: the state map may need expiry/cleanup.

## Production considerations
This version stores state in one JVM. In a horizontally scaled API, every server must enforce a shared limit. Use a shared store such as Redis and an atomic script/operation so reading, refilling and consuming a token occur together. Define key expiry, fail-open vs fail-closed behaviour when the store is unavailable, per-route policies, response headers and observability. A global `synchronized` lock is deliberately simple and may become a throughput bottleneck.

## Compile and run
```bash
javac RateLimiter.java
java RateLimiter
```
