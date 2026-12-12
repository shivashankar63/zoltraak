# LLD 7 — LRU Cache

## Problem
Implement a fixed-capacity cache that removes the least recently used entry when a new entry arrives and the cache is full. A successful read or update makes that entry the most recently used.

## Requirements implemented
- Generic key/value cache.
- `get(key)` and `put(key, value)`.
- Update an existing key without creating a duplicate node.
- Evict the least recently used key when capacity is exceeded.
- Expose a snapshot of usage order for demonstration.
- Synchronize public operations for thread safety within one cache instance.

## Data structures
1. **HashMap:** maps each key to its linked-list node, giving O(1) average lookup.
2. **Doubly linked list:** stores recency order. The head points toward the least recently used entry; the tail points toward the most recently used entry.
3. **Sentinel nodes:** dummy head and tail avoid special cases when inserting/removing at the ends.

## Main operations
| Operation | Work | Average time |
|---|---|---:|
| `get` | Map lookup, detach node, append before tail | O(1) |
| `put` existing key | Map lookup, update value, move node | O(1) |
| `put` new key | Add to map/list; possibly remove head.next | O(1) |
| Eviction | Remove least-recent node and its map entry | O(1) |

## Design concepts
- **Data-structure combination:** the map provides direct lookup while the linked list provides ordering.
- **Encapsulation:** node links are private implementation details.
- **Concurrency:** synchronized methods make each public operation atomic for this object. This is simple but limits parallel throughput because all operations share one monitor.

## Important edge cases
- Capacity must be positive.
- Reading a missing key returns `null` in this API.
- Updating a key should not increase cache size.
- Inserting beyond capacity must evict exactly one least-recent entry.
- A node must never appear twice in the list or remain in the map after eviction.

## Production considerations
Production caches often need TTL/expiry, maximum weight, eviction metrics, memory limits, loader behaviour, and a clear policy for null values. A high-throughput implementation may use segmented locks or a proven cache library. A distributed cache has different consistency and network-failure concerns; this in-process cache is not distributed.

## Compile and run
```bash
javac LRUCache.java
java LRUCache
```
