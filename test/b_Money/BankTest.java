package b_Money;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class BankTest {
    Currency SEK, DKK;
    Bank SweBank, Nordea, DanskeBank;

    @Before
    public void setUp() throws Exception {
        DKK = new Currency("DKK", 0.20);
        SEK = new Currency("SEK", 0.15);

        SweBank = new Bank("SweBank", SEK);
        Nordea = new Bank("Nordea", SEK);
        DanskeBank = new Bank("DanskeBank", DKK);

        SweBank.openAccount("Ulrika");
        SweBank.openAccount("Bob");
        Nordea.openAccount("Bob");
        DanskeBank.openAccount("Gertrud");

        SweBank.deposit("Ulrika", new Money(1000000, SEK)); // 100 SEK
        SweBank.deposit("Bob", new Money(500000, SEK));     // 50 SEK
    }

    @Test
    public void testGetName() {
        //  Bank must store its name correctly
        assertEquals("SweBank", SweBank.getName());
    }

    @Test
    public void testGetCurrency() {
        // Bank must store its base currency correctly

        assertEquals(SEK, SweBank.getCurrency());
    }

    @Test
    public void testOpenAccount() throws Exception {
        // Opening existing account should throw
        assertThrows(AccountExistsException.class, () -> SweBank.openAccount("Ulrika"));

        // Opening new account should not throw
        SweBank.openAccount("Kalle");
    }

    @Test
    public void testDeposit() throws Exception {
        //  deposit should increase balance

        SweBank.deposit("Bob", new Money(10000, SEK)); 
        assertEquals(Integer.valueOf(510000), SweBank.getBalance("Bob"));
    }

    @Test
    public void testWithdraw() throws Exception {
        //  withdraw decreases balance

        SweBank.withdraw("Ulrika", new Money(50000, SEK));
        assertEquals(Integer.valueOf(950000), SweBank.getBalance("Ulrika"));
    }

    @Test
    public void testGetBalance() throws Exception {
        // getBalance should return correct stored balance

        assertEquals(Integer.valueOf(1000000), SweBank.getBalance("Ulrika"));
    }

    @Test
    public void testTransferSameBank() throws Exception {
        // same-bank transfer should move money between accounts
        SweBank.transfer("Ulrika", "Bob", new Money(10000, SEK));

        assertEquals(Integer.valueOf(990000), SweBank.getBalance("Ulrika"));
        assertEquals(Integer.valueOf(510000), SweBank.getBalance("Bob"));
    }

    @Test
    public void testTransferOtherBank() throws Exception {
        // cross-bank transfer should withdraw and deposit correctly

        Nordea.deposit("Bob", new Money(100000, SEK)); // Bob at Nordea = 100 SEK

        // Ulrika (SweBank) sends 50 SEK → Bob (Nordea)
        SweBank.transfer("Ulrika", Nordea, "Bob", new Money(5000, SEK));

        assertEquals(Integer.valueOf(995000), SweBank.getBalance("Ulrika"));
        assertEquals(Integer.valueOf(105000), Nordea.getBalance("Bob"));
    }

    @Test
    public void testTimedPayment() throws Exception {
        // timed payments should trigger after correct number of ticks

        SweBank.addTimedPayment("Ulrika", "rent", 2, 1, new Money(10000, SEK), SweBank, "Bob");

        SweBank.tick(); // next=1 → next becomes 0 (no transfer yet)
        assertEquals(Integer.valueOf(1000000), SweBank.getBalance("Ulrika"));

        SweBank.tick(); // executes payment
        assertEquals(Integer.valueOf(990000), SweBank.getBalance("Ulrika"));
        assertEquals(Integer.valueOf(510000), SweBank.getBalance("Bob"));
    }
}
