# LLD 3 — Vending Machine

## Problem
Design a vending machine that displays products, accepts payment, dispenses an item, returns change, and supports cancellation/refund.

## Requirements implemented
- Keep product definitions and stock quantities.
- Select a product only when it is in stock.
- Accept one or more payment inputs.
- Dispense only after sufficient payment.
- Return excess money as change.
- Allow cancellation before dispensing and return the inserted amount.
- Reject operations that are invalid for the current machine state.

## Main classes
| Type | Responsibility |
|---|---|
| `Product` | Product code, name and price |
| `Inventory` | Product catalogue and stock counts |
| `VendingMachineService` | Coordinates selection, payment, dispensing and cancellation |
| `DispenseResult` | Result of a successful dispense |
| `MachineState` | Represents the machine's current state |

## State transitions
- `IDLE` → `PRODUCT_SELECTED` when a valid, available product is selected.
- `PRODUCT_SELECTED` → `PAYMENT_COMPLETE` when inserted money reaches the price.
- `PAYMENT_COMPLETE` → `DISPENSING` when dispensing begins.
- `DISPENSING` → `IDLE` after the item and change are handled.
- Cancellation from a pre-dispensing state returns money and resets to `IDLE`.

## Design concepts
- **State modelling:** the enum represents allowed lifecycle states and `requireState` rejects invalid operations.
- **Encapsulation:** inventory owns stock updates; callers cannot directly change the internal stock map.
- **Money representation:** prices and payments are integer paise rather than floating-point values, avoiding common rounding errors.
- **Synchronization:** serializes operations on this one machine object. A real machine is a single physical resource, but a fleet of machines would need separate state per machine.

## Important edge cases
- Selecting an unknown product.
- Selecting an out-of-stock product.
- Inserting zero or negative money.
- Attempting to dispense before enough money is inserted.
- Trying to select another product while a transaction is active.
- Cancelling while the machine is already dispensing.

## Production considerations
A real payment integration needs payment authorization/capture/refund semantics, durable transaction IDs, hardware failure handling, and reconciliation. If power fails after payment but before delivery, the system must know whether to dispense or refund. Stock changes and payment state should be persisted and recoverable.

## Compile and run
```bash
javac VendingMachine.java
java VendingMachine
```
