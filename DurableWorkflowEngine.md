# LLD 10 — Durable Workflow Execution Engine

## Problem
Design an engine that executes a long-running business process as a sequence of steps and can resume or compensate work when failures occur. Example: reserve inventory → charge payment → arrange shipment.

## Requirements implemented
- Define an ordered workflow as a list of steps.
- Execute each step and record its status/attempt count.
- Retry a failed step up to its configured maximum attempts.
- Skip steps already marked completed when resuming.
- Save workflow state after step progress.
- Compensate completed steps in reverse order when the business process must be undone.

## Main classes
| Type | Responsibility |
|---|---|
| `WorkflowAction` | Business operation and optional compensation operation |
| `WorkflowContext` | Shared execution data and action idempotency keys |
| `StepDefinition` | Name, action and retry limit for a step |
| `StepExecution` | Runtime status, attempts and last error for one step |
| `WorkflowInstance` | One execution with ID, steps, context and overall status |
| `WorkflowStore` | Persistence abstraction |
| `InMemoryWorkflowStore` | Demonstration store; not durable across process restart |
| `WorkflowEngine` | Starts, resumes, retries and compensates workflows |

## State model
Workflow states: `RUNNING`, `COMPLETED`, `FAILED`, `COMPENSATING`, `COMPENSATED`.

Step states: `PENDING`, `RUNNING`, `COMPLETED`, `FAILED`, `COMPENSATED`.

## Design concepts
- **State machine:** the engine makes progress using explicit workflow and step states.
- **Repository abstraction:** `WorkflowStore` separates orchestration from persistence implementation.
- **Checkpointing:** save after each successful step so a durable implementation can resume without replaying completed steps.
- **Retry:** retry transient step errors up to a configured limit.
- **Saga pattern:** compensation invokes completed operations' compensating actions in reverse order. This is not a database rollback; it is a new business action such as issuing a refund.
- **Idempotency:** each step gets a workflow-specific key. Real external services must also accept/use an idempotency key because an in-memory set is not sufficient across crashes.

## Critical failure scenario
Suppose payment succeeds, but the process crashes before the workflow records the payment step as complete. On restart, the engine may execute payment again. The real payment API call must therefore be idempotent, and the state transition must be persisted reliably. A checkpoint alone cannot eliminate the uncertainty between an external side effect and local persistence.

## Production considerations
The provided `InMemoryWorkflowStore` is intentionally not durable; its state disappears on process restart. A real engine needs transactional persistence, worker leases/heartbeats, task queues, retry scheduling, timeouts, cancellation, versioned workflow definitions, event history, observability and safe idempotency for external actions. Consider the transactional outbox pattern when publishing workflow tasks to a message broker. Compensation can itself fail and must be retryable and observable.

## Compile and run
```bash
javac DurableWorkflowEngine.java
java DurableWorkflowEngine
```
