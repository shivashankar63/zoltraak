# LLD 6 — Elevator System

## Problem
Design a building elevator controller that receives pickup/destination requests, assigns an elevator, queues stops, and moves each elevator while tracking direction and door state.

## Requirements implemented
- Model multiple elevators and valid floor ranges.
- Accept source/destination requests.
- Assign requests using a replaceable scheduling strategy.
- Maintain upward and downward stop queues.
- Move one floor per simulation tick.
- Open the door when a requested stop is reached.

## Main classes
| Type | Responsibility |
|---|---|
| `ElevatorRequest` | Source and destination floors |
| `Elevator` | Current floor, direction, door state and stop queues |
| `ElevatorSchedulingStrategy` | Chooses which elevator handles a pickup request |
| `NearestSuitableElevatorStrategy` | Scores distance, direction and pending work |
| `ElevatorController` | Receives requests and advances elevators |

## Design concepts
- **State modelling:** elevator direction and door state describe its current operating condition.
- **Strategy Pattern:** another scheduling policy (SCAN, destination grouping, load balancing) can replace the sample nearest-elevator strategy.
- **Data structures:** `TreeSet` keeps stops ordered; the downward set uses reverse ordering.
- **Encapsulation and synchronization:** state changes are performed through synchronized methods on each elevator.

## Important edge cases
- Invalid floor numbers.
- Source and destination are the same.
- No elevators configured.
- Elevator currently moving away from the pickup floor.
- Several requests target the same floor.
- New requests arrive while the elevator is moving.

## Scope limitations
This is a teaching simulation, not a complete elevator dispatch algorithm. A production controller must define direction-aware pickup rules, passenger capacity, overload sensors, door obstruction, emergency stop, fire mode, maintenance mode, destination cancellation, fairness and hardware event handling. Real-time elevator control is safety-critical and requires certified control systems; application-level business logic must not replace those safety mechanisms.

## Compile and run
```bash
javac ElevatorSystem.java
java ElevatorSystem
```
