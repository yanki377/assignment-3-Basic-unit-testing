package b_Money;

import java.util.Hashtable;

public class Bank {
    Hashtable<String, Account> accountlist = new Hashtable<String, Account>();
    private String name;
    private Currency currency;

    /**
     * New Bank
     * @param name Name of this bank
     * @param currency Base currency of this bank
     */
    Bank(String name, Currency currency) {
        this.name = name;
        this.currency = currency;
    }

    /** Get the name of this bank */
    public String getName() {
        return name;
    }

    /** Get the Currency of this bank */
    public Currency getCurrency() {
        return currency;
    }

    /**
     * Open an account at this bank.
     * @param accountid The ID of the account
     * @throws AccountExistsException If the account already exists
     */
    public void openAccount(String accountid) throws AccountExistsException {
        if (accountlist.containsKey(accountid)) {
            throw new AccountExistsException();
        } else {
            // BUGFIX: Previously the code incorrectly tried to fetch the account
            // instead of creating a new one. As a result, no new account was added.
            // Detected by BankTest.testOpenAccount.
            accountlist.put(accountid, new Account(accountid, currency));
        }
    }

    /**
     * Deposit money to an account
     * @param accountid Account to deposit to
     * @param money Money to deposit.
     * @throws AccountDoesNotExistException If the account does not exist
     */
    public void deposit(String accountid, Money money) throws AccountDoesNotExistException {
        Account account = accountlist.get(accountid);
        if (account == null) {
            throw new AccountDoesNotExistException();
        }
        account.deposit(money);
    }


    /**
     * Withdraw money from an account
     * @param accountid Account to withdraw from
     * @param money Money to withdraw
     * @throws AccountDoesNotExistException If the account does not exist
     */
    public void withdraw(String accountid, Money money) throws AccountDoesNotExistException {
        if (!accountlist.containsKey(accountid)) {
            throw new AccountDoesNotExistException();
        } else {
            Account account = accountlist.get(accountid);
            account.withdraw(money);    // ← DOĞRUSU BU
        }
    }

    /**
     * Get the balance of an account
     * @param accountid Account to get balance from
     * @return Balance of the account
     * @throws AccountDoesNotExistException If the account does not exist
     */
    public Integer getBalance(String accountid) throws AccountDoesNotExistException {
        if (!accountlist.containsKey(accountid)) {
            throw new AccountDoesNotExistException();
        } else {
            return accountlist.get(accountid).getBalance().getAmount();
        }
    }

    /**
     * Transfer money between two accounts (possibly different banks)
     */
    public void transfer(String fromaccount, Bank tobank, String toaccount, Money amount)
            throws AccountDoesNotExistException {
        if (!accountlist.containsKey(fromaccount) || !tobank.accountlist.containsKey(toaccount)) {
            throw new AccountDoesNotExistException();
        } else {
            accountlist.get(fromaccount).withdraw(amount);
            tobank.accountlist.get(toaccount).deposit(amount);
        }
    }

    /**
     * Transfer money between two accounts on the same bank
     */
    public void transfer(String fromaccount, String toaccount, Money amount)
            throws AccountDoesNotExistException {
        // BUGFIX: Originally the method transferred to the wrong account id.
        // It incorrectly used 'fromaccount' instead of 'toaccount'.
        // Detected by BankTest.testTransferSameBank.
        transfer(fromaccount, this, toaccount, amount);
    }

    /**
     * Add a timed payment
     */
    public void addTimedPayment(String accountid, String payid, Integer interval,
                                Integer next, Money amount, Bank tobank, String toaccount) {
        Account account = accountlist.get(accountid);
        account.addTimedPayment(payid, interval, next, amount, tobank, toaccount);
    }

    /**
     * Remove a timed payment
     */
    public void removeTimedPayment(String accountid, String id) {
        Account account = accountlist.get(accountid);
        account.removeTimedPayment(id);
    }

    /**
     * A time unit passes in the system
     */
    public void tick() {
        for (Account account : accountlist.values()) {
            account.tick();
        }
    }
}
