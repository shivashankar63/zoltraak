import java.util.*;

/**
 * LLD QUESTION 3: VENDING MACHINE
 * Java 17+. Compile: javac VendingMachine.java | Run: java VendingMachine
 * Implements explicit machine states, inventory checks, payment collection,
 * change calculation and cancellation/refund.
 */
public class VendingMachine {
    enum MachineState { IDLE, PRODUCT_SELECTED, PAYMENT_COMPLETE, DISPENSING }

    static final class Product {
        final String code;
        final String name;
        final int pricePaise;
        Product(String code, String name, int pricePaise) {
            if (code == null || code.isBlank() || name == null || name.isBlank())
                throw new IllegalArgumentException("Product code and name are required");
            if (pricePaise <= 0) throw new IllegalArgumentException("Price must be positive");
            this.code = code;
            this.name = name;
            this.pricePaise = pricePaise;
        }
    }

    static final class Inventory {
        private final Map<String, Product> products = new HashMap<>();
        private final Map<String, Integer> stock = new HashMap<>();

        void addProduct(Product product, int quantity) {
            Objects.requireNonNull(product);
            if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
            Product existing = products.putIfAbsent(product.code, product);
            if (existing != null && existing != product)
                throw new IllegalArgumentException("Product code already registered");
            stock.merge(product.code, quantity, Math::addExact);
        }

        Product getAvailableProduct(String code) {
            Product product = products.get(code);
            if (product == null) throw new NoSuchElementException("Unknown product: " + code);
            if (stock.getOrDefault(code, 0) <= 0) throw new IllegalStateException("Out of stock");
            return product;
        }

        void decrement(String code) {
            int current = stock.getOrDefault(code, 0);
            if (current <= 0) throw new IllegalStateException("Out of stock");
            stock.put(code, current - 1);
        }

        int quantity(String code) { return stock.getOrDefault(code, 0); }
    }

    static final class DispenseResult {
        final String productName;
        final int changePaise;
        DispenseResult(String productName, int changePaise) {
            this.productName = productName;
            this.changePaise = changePaise;
        }
        public String toString() {
            return "Dispensed " + productName + "; change returned ₹"
                    + String.format(Locale.ROOT, "%.2f", changePaise / 100.0);
        }
    }

    static final class VendingMachineService {
        private final Inventory inventory;
        private MachineState state = MachineState.IDLE;
        private Product selectedProduct;
        private int insertedPaise;

        VendingMachineService(Inventory inventory) { this.inventory = Objects.requireNonNull(inventory); }

        synchronized void selectProduct(String productCode) {
            requireState(MachineState.IDLE);
            selectedProduct = inventory.getAvailableProduct(productCode);
            insertedPaise = 0;
            state = MachineState.PRODUCT_SELECTED;
        }

        synchronized void insertMoney(int amountPaise) {
            requireState(MachineState.PRODUCT_SELECTED);
            if (amountPaise <= 0) throw new IllegalArgumentException("Inserted amount must be positive");
            insertedPaise = Math.addExact(insertedPaise, amountPaise);
            if (insertedPaise >= selectedProduct.pricePaise) state = MachineState.PAYMENT_COMPLETE;
        }

        synchronized DispenseResult dispense() {
            requireState(MachineState.PAYMENT_COMPLETE);
            state = MachineState.DISPENSING;
            try {
                // Stock is decremented only after sufficient payment has been received.
                inventory.decrement(selectedProduct.code);
                DispenseResult result = new DispenseResult(
                        selectedProduct.name, insertedPaise - selectedProduct.pricePaise);
                reset();
                return result;
            } catch (RuntimeException failure) {
                // A physical machine would need a reliable refund/reconciliation flow here.
                state = MachineState.PRODUCT_SELECTED;
                throw failure;
            }
        }

        synchronized int cancelAndRefund() {
            if (state == MachineState.IDLE) return 0;
            if (state == MachineState.DISPENSING)
                throw new IllegalStateException("Cannot cancel while dispensing");
            int refund = insertedPaise;
            reset();
            return refund;
        }

        synchronized MachineState getState() { return state; }

        private void requireState(MachineState expected) {
            if (state != expected)
                throw new IllegalStateException("Expected state " + expected + " but was " + state);
        }

        private void reset() {
            state = MachineState.IDLE;
            selectedProduct = null;
            insertedPaise = 0;
        }
    }

    public static void main(String[] args) {
        Inventory inventory = new Inventory();
        inventory.addProduct(new Product("A1", "Coffee", 2500), 5);
        inventory.addProduct(new Product("B1", "Tea", 1500), 3);
        VendingMachineService machine = new VendingMachineService(inventory);

        machine.selectProduct("A1");
        machine.insertMoney(1000);
        machine.insertMoney(2000);
        System.out.println(machine.dispense());
        System.out.println("Coffee stock remaining: " + inventory.quantity("A1"));
        System.out.println("Machine state: " + machine.getState());

        machine.selectProduct("B1");
        machine.insertMoney(500);
        int refund = machine.cancelAndRefund();
        System.out.printf("Cancellation refund: ₹%.2f%n", refund / 100.0);
    }
}
