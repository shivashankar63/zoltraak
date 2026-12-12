# LLD 2 — Parking Lot

## Problem
Design a parking lot with multiple floors and different vehicle/spot sizes. The system should allocate a compatible free spot, issue a ticket, calculate the fee at exit, and release the spot.

## Requirements implemented
- Support motorcycles, cars and trucks.
- Support motorcycle, compact and large spots.
- Multiple floors, each containing spots.
- Reject a vehicle that is already parked.
- Allocate only a compatible empty spot.
- Generate an entry ticket and calculate an hourly exit fee.

## Main classes and responsibilities
| Type | Responsibility |
|---|---|
| `Vehicle` | Registration number and vehicle type |
| `ParkingSpot` | Spot type, occupancy and compatibility check |
| `ParkingFloor` | Groups spots on one floor |
| `ParkingLotModel` | Owns the floors |
| `ParkingTicket` | Records the vehicle, spot and entry time |
| `ParkingService` | Coordinates entry and exit use cases |
| `ParkingStrategy` | Abstraction for choosing a spot |
| `FeeStrategy` | Abstraction for calculating parking charges |

## Relationships
- `ParkingLot` contains many `ParkingFloor` objects.
- A `ParkingFloor` contains many `ParkingSpot` objects.
- A `ParkingTicket` refers to one `Vehicle` and one `ParkingSpot`.
- `ParkingService` depends on strategy interfaces rather than hard-coding allocation and pricing rules.

## Design concepts
- **Composition:** a lot is made up of floors; floors are made up of spots.
- **Strategy Pattern:** `FirstAvailableStrategy` and `HourlyFeeStrategy` can be replaced without changing the service's main flow.
- **Encapsulation:** a spot controls its own `park` and `vacate` operations.
- **Synchronization:** prevents two local Java threads from taking the same spot through this service instance.

## Important edge cases
- Vehicle registration already has an active ticket.
- No compatible free spot exists.
- A spot is already occupied.
- Exit is requested for a vehicle with no active ticket.
- Exit time is earlier than entry time.

## Production considerations
This is an in-memory learning implementation. A real multi-instance service should persist tickets and spot occupancy in a database. Use a transaction or conditional update to reserve a spot, a unique active-ticket constraint per vehicle, and an idempotent exit/payment operation. Pricing rules should also account for grace periods, daily caps, lost tickets and different vehicle rates.

## Compile and run
```bash
javac ParkingLot.java
java ParkingLot
```
