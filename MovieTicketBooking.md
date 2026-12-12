# LLD 5 — Movie Ticket Booking

## Problem
Design a booking system where a customer selects a show and seats, temporarily reserves them, pays, and receives a confirmed booking. The critical invariant is that the same seat for the same show cannot be confirmed twice.

## Requirements implemented
- Model movies, shows, theatres and seats.
- Hold multiple seats temporarily.
- Give a hold an expiry time.
- Reject seats that are already held or booked.
- Capture payment and confirm the booking.
- Cancel a still-held booking.

## Main classes
| Type | Responsibility |
|---|---|
| `Movie` | Movie catalogue information |
| `Seat` | Seat identity and row/number |
| `Show` | A movie scheduled at a theatre and time, with its seats |
| `Booking` | Customer's selected seats and booking lifecycle |
| `PaymentGateway` | Payment provider abstraction |
| `BookingService` | Seat holds, expiry, payment coordination and confirmation |

## Booking lifecycle
`HELD` → `CONFIRMED` after payment succeeds.

`HELD` → `EXPIRED` when its hold deadline passes.

`HELD` → `CANCELLED` when the customer cancels before confirmation.

## Design concepts
- **Temporary reservation:** holding a seat prevents a second customer from taking it while the first customer pays.
- **State transition:** a booking cannot be confirmed after it expires or is cancelled.
- **External service abstraction:** `PaymentGateway` separates booking logic from a specific payment provider.
- **Synchronization:** protects the in-memory seat-hold maps within one JVM instance.

## Critical concurrency issue
Two users can request the same seat at almost the same time. A simple "check then insert" without atomicity creates a double-booking race. This example makes the check-and-hold operation synchronized. A real service must enforce the invariant in shared durable storage, typically with a transaction, row lock or conditional update plus a unique constraint on `(show_id, seat_id)` for confirmed bookings.

## Production considerations
Payment and booking are separate systems. Consider payment authorization followed by capture, idempotency keys for retries, payment timeouts, refund/void handling, a background job to expire holds, and recovery if payment succeeds but the application crashes before booking confirmation. Avoid holding database transactions open while calling a slow payment provider.

## Compile and run
```bash
javac MovieTicketBooking.java
java MovieTicketBooking
```
