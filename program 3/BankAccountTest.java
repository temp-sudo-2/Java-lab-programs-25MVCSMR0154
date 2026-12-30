import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;

public class BankAccountTest {
    private static int passed = 0, failed = 0;

    /** A dishonest BigDecimal that claims to be positive. */
    static class LyingDecimal extends BigDecimal {
        LyingDecimal(String v) { super(v); }
        @Override public int signum() { return 1; }
    }

    static BigDecimal money(String s) { return new BigDecimal(s); }

    static BankAccount fresh() { return new BankAccount("SB001", "Asha", money("100.00")); }

    static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    /** The attack must throw, and the balance must stay at 100. */
    static void rejects(String name, java.util.function.Consumer<BankAccount> attack) {
        BankAccount a = fresh();
        boolean threw = false;
        try { attack.accept(a); } catch (RuntimeException e) { threw = true; }
        check(name, threw && a.getBalance().compareTo(money("100")) == 0);
    }

    public static void main(String[] args) throws InterruptedException {
        BankAccount a = fresh();
        a.deposit(money("50"));
        check("deposit adds money", a.getBalance().compareTo(money("150")) == 0);
        a.withdraw(money("150"));
        check("withdrawing everything leaves zero", a.getBalance().signum() == 0);
        a.setBalance(money("25.50"));
        check("valid setBalance works", a.getBalance().compareTo(money("25.5")) == 0);

        rejects("overdraw by 0.01", x -> x.withdraw(money("100.01")));
        rejects("negative setBalance", x -> x.setBalance(money("-1")));
        rejects("negative deposit", x -> x.deposit(money("-500")));
        rejects("negative withdrawal", x -> x.withdraw(money("-500")));
        rejects("zero deposit", x -> x.deposit(BigDecimal.ZERO));
        rejects("null balance", x -> x.setBalance(null));
        rejects("fraction of a paisa", x -> x.deposit(money("0.001")));
        rejects("lying BigDecimal subclass", x -> x.setBalance(new LyingDecimal("-500")));

        boolean threw = false;
        try { new BankAccount("SB002", "Ravi", money("-10")); }
        catch (IllegalArgumentException e) { threw = true; }
        check("negative opening balance", threw);

        BankAccount b = fresh();
        BigDecimal copy = b.getBalance();
        copy = copy.subtract(money("1000"));
        check("changing returned value has no effect",
              b.getBalance().compareTo(money("100")) == 0);

        boolean allPrivate = true;
        for (Field f : BankAccount.class.getDeclaredFields()) {
            allPrivate &= Modifier.isPrivate(f.getModifiers());
        }
        check("all fields are private", allPrivate);
        check("class is final", Modifier.isFinal(BankAccount.class.getModifiers()));

        // 500 threads each try to withdraw 1 from a balance of 100
        BankAccount c = fresh();
        Thread[] threads = new Thread[500];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                try { c.withdraw(BigDecimal.ONE); }
                catch (IllegalStateException expected) { }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        check("concurrent withdrawals stop at zero", c.getBalance().signum() == 0);

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
