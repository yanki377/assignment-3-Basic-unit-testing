package b_Money;

import java.util.Hashtable;

public class Account {
    private String name;
    private Money balance;
    private Hashtable<String, TimedPayment> timedPayments = new Hashtable<>();

    public Account(String name, Currency currency) {
        this.name = name;
        this.balance = new Money(0, currency);
    }

    public String getName() {
        return name;
    }

    public Money getBalance() {
        return balance;
    }

    public void deposit(Money money) {
        balance = balance.add(money);
    }

    public void withdraw(Money money) {
        balance = balance.sub(money);
    }

    public void addTimedPayment(String id, int interval, int next, Money amount, Bank bank, String toAccount) {
        timedPayments.put(id, new TimedPayment(interval, next, amount, bank, toAccount));
    }

    public void removeTimedPayment(String id) {
        timedPayments.remove(id);
    }

    public boolean timedPaymentExists(String id) {
        return timedPayments.containsKey(id);
    }

    public void tick() {
        for (TimedPayment tp : timedPayments.values()) {
            tp.tick();
        }
    }

    private class TimedPayment {
        private int interval;
        private int next;
        private Money amount;
        private Bank bank;
        private String toAccountName;

        public TimedPayment(int interval, int next, Money amount, Bank bank, String toAccountName) {
            this.interval = interval;
            this.next = next;
            this.amount = amount;
            this.bank = bank;
            this.toAccountName = toAccountName;
        }

        public void tick() {
            if (next == 0) {

                // BUGFIX: Original student code reset next incorrectly (next = interval - 1).
                // This caused wrong timing behaviour in repeating payments.
                // The failing test was AccountTest.testTimedPayment.

                // Execute actual payment
                withdraw(amount);
                try {
                    bank.deposit(toAccountName, amount);
                } catch (AccountDoesNotExistException e) {
                    // BUGFIX: If transfer fails, revert the withdrawn amount.
                    // Test reveals balance should not change on failure.
                    deposit(amount);
                }
                next = interval;
            } else {
                next--;// countdown until the next payment
            }
        }
    }
}
