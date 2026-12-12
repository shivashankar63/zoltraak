import java.util.*;

/**
 * LLD QUESTION 4: SPLITWISE / EXPENSE SHARING
 * Java 17+. Compile: javac Splitwise.java | Run: java Splitwise
 * Supports equal, exact and percentage splits and calculates net settlements.
 */
public class Splitwise {
    static final class User {
        final String id, name;
        User(String id, String name) {
            if (id == null || id.isBlank() || name == null || name.isBlank())
                throw new IllegalArgumentException("User ID and name are required");
            this.id = id; this.name = name;
        }
        public String toString() { return name + "(" + id + ")"; }
    }

    record Split(User user, long amountPaise) {}
    record Settlement(User debtor, User creditor, long amountPaise) {}

    interface SplitStrategy {
        List<Split> calculate(long totalPaise, List<User> participants, List<Long> inputs);
    }

    static final class EqualSplit implements SplitStrategy {
        public List<Split> calculate(long total, List<User> users, List<Long> ignored) {
            validateParticipants(users);
            long each = total / users.size();
            long remainder = total % users.size();
            List<Split> result = new ArrayList<>();
            for (int i = 0; i < users.size(); i++)
                result.add(new Split(users.get(i), each + (i < remainder ? 1 : 0)));
            return result;
        }
    }

    static final class ExactSplit implements SplitStrategy {
        public List<Split> calculate(long total, List<User> users, List<Long> amounts) {
            validateParticipants(users);
            if (amounts == null || amounts.size() != users.size())
                throw new IllegalArgumentException("Provide one exact amount per participant");
            if (amounts.stream().anyMatch(v -> v == null || v < 0))
                throw new IllegalArgumentException("Split amounts cannot be negative");
            long sum = amounts.stream().mapToLong(Long::longValue).sum();
            if (sum != total) throw new IllegalArgumentException("Exact split must equal expense total");
            List<Split> result = new ArrayList<>();
            for (int i = 0; i < users.size(); i++) result.add(new Split(users.get(i), amounts.get(i)));
            return result;
        }
    }

    static final class PercentageSplit implements SplitStrategy {
        public List<Split> calculate(long total, List<User> users, List<Long> percentages) {
            validateParticipants(users);
            if (percentages == null || percentages.size() != users.size())
                throw new IllegalArgumentException("Provide one percentage per participant");
            if (percentages.stream().anyMatch(v -> v == null || v < 0)
                    || percentages.stream().mapToLong(Long::longValue).sum() != 100)
                throw new IllegalArgumentException("Percentages must be non-negative and total 100");
            List<Split> result = new ArrayList<>();
            long assigned = 0;
            for (int i = 0; i < users.size(); i++) {
                long share = i == users.size() - 1
                        ? total - assigned : total * percentages.get(i) / 100;
                assigned += share;
                result.add(new Split(users.get(i), share));
            }
            return result;
        }
    }

    static final class Expense {
        final String id = UUID.randomUUID().toString();
        final String description;
        final User paidBy;
        final long totalPaise;
        final List<Split> splits;
        Expense(String description, User paidBy, long totalPaise, List<Split> splits) {
            this.description = description;
            this.paidBy = paidBy;
            this.totalPaise = totalPaise;
            this.splits = List.copyOf(splits);
        }
    }

    static final class ExpenseService {
        private final Map<String, User> users = new HashMap<>();
        private final List<Expense> expenses = new ArrayList<>();

        void addUser(User user) {
            if (users.putIfAbsent(user.id, user) != null)
                throw new IllegalArgumentException("User already exists");
        }

        Expense addExpense(String description, User payer, long totalPaise,
                           List<User> participants, SplitStrategy strategy, List<Long> inputs) {
            if (description == null || description.isBlank())
                throw new IllegalArgumentException("Description is required");
            if (!users.containsKey(payer.id)) throw new IllegalArgumentException("Payer is not registered");
            if (totalPaise <= 0) throw new IllegalArgumentException("Expense must be positive");
            for (User participant : participants)
                if (!users.containsKey(participant.id)) throw new IllegalArgumentException("Unknown participant");

            List<Split> splits = strategy.calculate(totalPaise, participants, inputs);
            long splitTotal = splits.stream().mapToLong(Split::amountPaise).sum();
            if (splitTotal != totalPaise) throw new IllegalStateException("Split total invariant violated");
            Expense expense = new Expense(description, payer, totalPaise, splits);
            expenses.add(expense);
            return expense;
        }

        /** Positive net means the person should receive money; negative means they owe. */
        Map<User, Long> calculateNetBalances() {
            Map<String, Long> netByUser = new HashMap<>();
            for (Expense expense : expenses) {
                netByUser.merge(expense.paidBy.id, expense.totalPaise, Long::sum);
                for (Split split : expense.splits)
                    netByUser.merge(split.user.id, -split.amountPaise(), Long::sum);
            }
            Map<User, Long> result = new LinkedHashMap<>();
            netByUser.forEach((id, amount) -> result.put(users.get(id), amount));
            return result;
        }

        /** Greedy settlement: each transfer clears at least one debtor/creditor. */
        List<Settlement> simplifyDebts() {
            Map<User, Long> balances = calculateNetBalances();
            List<Map.Entry<User, Long>> debtors = new ArrayList<>();
            List<Map.Entry<User, Long>> creditors = new ArrayList<>();
            for (var entry : balances.entrySet()) {
                if (entry.getValue() < 0) debtors.add(Map.entry(entry.getKey(), entry.getValue()));
                else if (entry.getValue() > 0) creditors.add(Map.entry(entry.getKey(), entry.getValue()));
            }
            List<Settlement> result = new ArrayList<>();
            int d = 0, c = 0;
            long debtorRemaining = debtors.isEmpty() ? 0 : -debtors.get(0).getValue();
            long creditorRemaining = creditors.isEmpty() ? 0 : creditors.get(0).getValue();
            while (d < debtors.size() && c < creditors.size()) {
                long transfer = Math.min(debtorRemaining, creditorRemaining);
                result.add(new Settlement(debtors.get(d).getKey(), creditors.get(c).getKey(), transfer));
                debtorRemaining -= transfer;
                creditorRemaining -= transfer;
                if (debtorRemaining == 0 && ++d < debtors.size()) debtorRemaining = -debtors.get(d).getValue();
                if (creditorRemaining == 0 && ++c < creditors.size()) creditorRemaining = creditors.get(c).getValue();
            }
            return result;
        }
    }

    private static void validateParticipants(List<User> users) {
        if (users == null || users.isEmpty()) throw new IllegalArgumentException("Participants required");
        if (new HashSet<>(users.stream().map(u -> u.id).toList()).size() != users.size())
            throw new IllegalArgumentException("A participant can appear only once");
    }

    public static void main(String[] args) {
        User asha = new User("U1", "Asha");
        User bala = new User("U2", "Bala");
        User charan = new User("U3", "Charan");
        ExpenseService service = new ExpenseService();
        service.addUser(asha); service.addUser(bala); service.addUser(charan);

        // Asha paid ₹900; all three share equally (₹300 each).
        service.addExpense("Dinner", asha, 90_000, List.of(asha, bala, charan),
                new EqualSplit(), List.of());

        System.out.println("Net balances (positive means the person receives):");
        service.calculateNetBalances().forEach((user, amount) ->
                System.out.printf("%s: ₹%.2f%n", user.name, amount / 100.0));

        System.out.println("Suggested settlements:");
        for (Settlement s : service.simplifyDebts())
            System.out.printf("%s pays %s ₹%.2f%n", s.debtor.name, s.creditor.name, s.amountPaise / 100.0);
    }
}
