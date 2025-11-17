package b_Money;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)   // Testleri alfabetik sırayla çalıştır
public class AccountTest {

    Currency SEK;
    Bank SweBank;
    Account testAccount;

    @Before
    public void setUp() throws Exception {
        // setup should correctly initialize balances and accounts

        SEK = new Currency("SEK", 0.15);
        SweBank = new Bank("SweBank", SEK);
        SweBank.openAccount("Alice");

        testAccount = new Account("Hans", SEK);
        testAccount.deposit(new Money(10000000, SEK)); // 100000.00 SEK

        SweBank.deposit("Alice", new Money(10000, SEK)); // 100 SEK
    }

    @Test
    public void test1_AddRemoveTimedPayment() {
        // should add and remove timed payment entries

        testAccount.addTimedPayment("p1", 5, 1, new Money(10000, SEK), SweBank, "Alice");
        assertTrue(testAccount.timedPaymentExists("p1"));

        testAccount.removeTimedPayment("p1");
        assertFalse(testAccount.timedPaymentExists("p1"));
    }

    @Test
    public void testAddWithdraw() {
        // deposit and withdraw must update balance correctly
        testAccount.deposit(new Money(10000, SEK));
        assertEquals(Integer.valueOf(10010000), testAccount.getBalance().getAmount());

        // 10 010 000 - 50 000 = 9 960 000
        testAccount.withdraw(new Money(50000, SEK));
        assertEquals(Integer.valueOf(9960000), testAccount.getBalance().getAmount());
    }


    @Test
    public void test3_GetBalance() {
        // getBalance should return stored balance

        assertEquals(Integer.valueOf(10000000), testAccount.getBalance().getAmount());
    }

    @Test
    public void test4_TimedPayment() throws AccountDoesNotExistException {
        // timed payments must trigger after correct number of ticks

        testAccount.addTimedPayment("p1", 2, 1, new Money(10000, SEK), SweBank, "Alice");

        // nothing yet
        testAccount.tick();
        assertEquals(Integer.valueOf(10000000), testAccount.getBalance().getAmount());
        assertEquals(Integer.valueOf(10000), SweBank.getBalance("Alice"));

        // executes payment
        testAccount.tick();
        assertEquals(Integer.valueOf(9990000), testAccount.getBalance().getAmount());
        assertEquals(Integer.valueOf(20000), SweBank.getBalance("Alice"));
    }
}
