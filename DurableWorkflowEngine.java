import java.util.*;

/**
 * LLD QUESTION 10: DURABLE WORKFLOW EXECUTION ENGINE (EDUCATIONAL MODEL)
 * Java 17+. Compile: javac DurableWorkflowEngine.java | Run: java DurableWorkflowEngine
 * Models workflow steps, checkpoints, retries, state transitions and Saga compensation.
 * Important: repository is in-memory here, so this demo is not crash-durable.
 */
public class DurableWorkflowEngine {
    enum WorkflowStatus { RUNNING, COMPLETED, FAILED, COMPENSATING, COMPENSATED }
    enum StepStatus { PENDING, RUNNING, COMPLETED, FAILED, COMPENSATED }

    interface WorkflowAction {
        void execute(WorkflowContext context) throws Exception;
        default void compensate(WorkflowContext context) throws Exception { }
    }

    static final class WorkflowContext {
        final String workflowId;
        final Map<String, Object> data = new HashMap<>();
        final Set<String> completedActionKeys = new HashSet<>();
        WorkflowContext(String workflowId) { this.workflowId = workflowId; }
    }

    static final class StepDefinition {
        final String name;
        final WorkflowAction action;
        final int maxAttempts;
        StepDefinition(String name, WorkflowAction action, int maxAttempts) {
            if (name == null || name.isBlank()) throw new IllegalArgumentException("Step name required");
            if (maxAttempts <= 0) throw new IllegalArgumentException("maxAttempts must be positive");
            this.name = name; this.action = Objects.requireNonNull(action); this.maxAttempts = maxAttempts;
        }
    }

    static final class StepExecution {
        final StepDefinition definition;
        StepStatus status = StepStatus.PENDING;
        int attempts;
        String lastError;
        StepExecution(StepDefinition definition) { this.definition = definition; }
    }

    static final class WorkflowInstance {
        final String id = UUID.randomUUID().toString();
        final List<StepExecution> steps;
        final WorkflowContext context;
        WorkflowStatus status = WorkflowStatus.RUNNING;
        WorkflowInstance(List<StepDefinition> definitions) {
            if (definitions == null || definitions.isEmpty()) throw new IllegalArgumentException("Workflow needs steps");
            this.steps = definitions.stream().map(StepExecution::new).toList();
            this.context = new WorkflowContext(id);
        }
    }

    /** Repository abstraction. Replace this in-memory implementation with a database in a real engine. */
    interface WorkflowStore {
        void save(WorkflowInstance workflow);
        WorkflowInstance find(String workflowId);
    }

    static final class InMemoryWorkflowStore implements WorkflowStore {
        private final Map<String, WorkflowInstance> workflows = new HashMap<>();
        public synchronized void save(WorkflowInstance workflow) { workflows.put(workflow.id, workflow); }
        public synchronized WorkflowInstance find(String id) {
            WorkflowInstance workflow = workflows.get(id);
            if (workflow == null) throw new NoSuchElementException("Workflow not found: " + id);
            return workflow;
        }
    }

    static final class WorkflowEngine {
        private final WorkflowStore store;
        WorkflowEngine(WorkflowStore store) { this.store = Objects.requireNonNull(store); }

        WorkflowInstance start(List<StepDefinition> definitions) {
            WorkflowInstance workflow = new WorkflowInstance(definitions);
            store.save(workflow);
            execute(workflow);
            return workflow;
        }

        /** Re-runs pending/failed work for a workflow whose status is still RUNNING. */
        void resume(String workflowId) {
            WorkflowInstance workflow = store.find(workflowId);
            if (workflow.status != WorkflowStatus.RUNNING)
                throw new IllegalStateException("Only a RUNNING workflow can be resumed");
            execute(workflow);
        }

        private void execute(WorkflowInstance workflow) {
            for (StepExecution step : workflow.steps) {
                if (step.status == StepStatus.COMPLETED) continue;
                if (!runStepWithRetry(workflow, step)) {
                    workflow.status = WorkflowStatus.FAILED;
                    store.save(workflow);
                    return;
                }
                // Checkpoint after each successful step. Durable storage must commit this atomically.
                store.save(workflow);
            }
            workflow.status = WorkflowStatus.COMPLETED;
            store.save(workflow);
        }

        private boolean runStepWithRetry(WorkflowInstance workflow, StepExecution step) {
            while (step.attempts < step.definition.maxAttempts) {
                step.attempts++;
                step.status = StepStatus.RUNNING;
                String actionKey = workflow.id + ":" + step.definition.name;
                try {
                    if (!workflow.context.completedActionKeys.contains(actionKey)) {
                        step.definition.action.execute(workflow.context);
                        workflow.context.completedActionKeys.add(actionKey);
                    }
                    step.status = StepStatus.COMPLETED;
                    step.lastError = null;
                    return true;
                } catch (Exception error) {
                    step.status = StepStatus.FAILED;
                    step.lastError = error.getMessage();
                }
                store.save(workflow);
            }
            return false;
        }

        /** Runs completed compensations in reverse order (Saga-style rollback). */
        void compensate(String workflowId) {
            WorkflowInstance workflow = store.find(workflowId);
            if (workflow.status != WorkflowStatus.COMPLETED && workflow.status != WorkflowStatus.FAILED)
                throw new IllegalStateException("Workflow cannot be compensated in its current state");

            workflow.status = WorkflowStatus.COMPENSATING;
            store.save(workflow);
            List<StepExecution> reverse = new ArrayList<>(workflow.steps);
            Collections.reverse(reverse);

            for (StepExecution step : reverse) {
                if (step.status != StepStatus.COMPLETED) continue;
                try {
                    step.definition.action.compensate(workflow.context);
                    step.status = StepStatus.COMPENSATED;
                    store.save(workflow);
                } catch (Exception error) {
                    step.lastError = "Compensation failed: " + error.getMessage();
                    workflow.status = WorkflowStatus.FAILED;
                    store.save(workflow);
                    return;
                }
            }
            workflow.status = WorkflowStatus.COMPENSATED;
            store.save(workflow);
        }
    }

    public static void main(String[] args) {
        WorkflowEngine engine = new WorkflowEngine(new InMemoryWorkflowStore());

        StepDefinition reserveInventory = new StepDefinition("reserve-inventory", new WorkflowAction() {
            public void execute(WorkflowContext context) {
                context.data.put("inventoryReserved", true);
                System.out.println("1. Inventory reserved");
            }
            public void compensate(WorkflowContext context) {
                context.data.put("inventoryReserved", false);
                System.out.println("Compensation: inventory reservation released");
            }
        }, 3);

        StepDefinition chargePayment = new StepDefinition("charge-payment", new WorkflowAction() {
            public void execute(WorkflowContext context) {
                context.data.put("paymentCharged", true);
                System.out.println("2. Payment charged");
            }
            public void compensate(WorkflowContext context) {
                context.data.put("paymentRefunded", true);
                System.out.println("Compensation: payment refunded");
            }
        }, 3);

        StepDefinition arrangeShipment = new StepDefinition("arrange-shipment", new WorkflowAction() {
            public void execute(WorkflowContext context) {
                context.data.put("shipmentCreated", true);
                System.out.println("3. Shipment arranged");
            }
            public void compensate(WorkflowContext context) {
                context.data.put("shipmentCancelled", true);
                System.out.println("Compensation: shipment cancelled");
            }
        }, 3);

        WorkflowInstance workflow = engine.start(List.of(reserveInventory, chargePayment, arrangeShipment));
        System.out.println("Workflow state: " + workflow.status);
        engine.compensate(workflow.id);
        System.out.println("State after compensation: " + workflow.status);
        System.out.println("Context data: " + workflow.context.data);
    }
}
