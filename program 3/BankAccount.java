import java.math.BigDecimal;
import java.util.Objects;

/** A bank account. Invariant: balance is never negative. */
public final class BankAccount {          // final: no subclass can weaken the rules
    private final String accountNumber;
    private String ownerName;
    private BigDecimal balance;           // BigDecimal avoids floating-point errors

    public BankAccount(String accountNumber, String ownerName, BigDecimal openingBalance) {
        this.accountNumber = requireText(accountNumber, "Account number");
        this.ownerName = requireText(ownerName, "Owner name");
        this.balance = requireNonNegative(openingBalance);
    }

    // Accessors (String and BigDecimal values stored here are immutable)
    public String getAccountNumber() { return accountNumber; }
    public String getOwnerName() { return ownerName; }
    public synchronized BigDecimal getBalance() { return balance; }

    // Mutators: validate first, assign last, so a rejected call changes nothing
    public void setOwnerName(String name) {
        ownerName = requireText(name, "Owner name");
    }

    public synchronized void setBalance(BigDecimal newBalance) {
        balance = requireNonNegative(newBalance);
    }

    public synchronized void deposit(BigDecimal amount) {
        balance = balance.add(requirePositive(amount));
    }

    public synchronized void withdraw(BigDecimal amount) {
        BigDecimal value = requirePositive(amount);
        if (value.compareTo(balance) > 0) {
            throw new IllegalStateException("Insufficient funds");
        }
        balance = balance.subtract(value);
    }

    private static String requireText(String text, String label) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required");
        }
        return text;
    }

    private static BigDecimal requireNonNegative(BigDecimal input) {
        Objects.requireNonNull(input, "Amount is required");
        // BigDecimal is not final, so copy into a genuine one before checking it
        BigDecimal value = new BigDecimal(input.toString());
        if (value.signum() < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        if (value.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("At most 2 decimal places");
        }
        return value;
    }

    private static BigDecimal requirePositive(BigDecimal input) {
        BigDecimal value = requireNonNegative(input);
        if (value.signum() == 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        return value;
    }
}
