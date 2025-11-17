package b_Money;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class MoneyTest {
    Currency SEK, DKK, EUR;
    Money SEK100, EUR10, SEK200, EUR20, SEK0, EUR0, SEKn100;

    @Before
    public void setUp() throws Exception {
        SEK = new Currency("SEK", 0.15);
        DKK = new Currency("DKK", 0.20);
        EUR = new Currency("EUR", 1.5);

        SEK100 = new Money(10000, SEK);
        EUR10 = new Money(1000, EUR);
        SEK200 = new Money(20000, SEK);
        EUR20 = new Money(2000, EUR);
        SEK0 = new Money(0, SEK);
        EUR0 = new Money(0, EUR);
        SEKn100 = new Money(-10000, SEK);
    }

    @Test
    public void testGetAmount() {
        // to ensure Money stores its Currency reference correctly
        assertEquals(Integer.valueOf(10000), SEK100.getAmount());
        assertEquals(Integer.valueOf(1000), EUR10.getAmount());
    }

    @Test
    public void testGetCurrency() {
        // money must store and return its currency

        assertEquals(SEK, SEK100.getCurrency());
        assertEquals(EUR, EUR10.getCurrency());
    }

    @Test
    public void testToString() {
        // to verify formatting "major.minor CUR"
        assertEquals("100.00 SEK", SEK100.toString());
        assertEquals("10.00 EUR", EUR10.toString());
        assertEquals("0.00 SEK", SEK0.toString());
        assertEquals("-100.00 SEK", SEKn100.toString());
    }

    @Test
    public void testGlobalValue() {
        // toensure universalValue uses correct rate computation
        assertEquals(Integer.valueOf(1500), SEK100.universalValue()); 
        assertEquals(Integer.valueOf(1500), EUR10.universalValue());
    }

    @Test
    public void testEqualsMoney() {
        // equality based on universal value, not currency & amount
        assertTrue(SEK100.equals(EUR10));
        // 200 SEK → universal = 30
        // 20 EUR → universal = 30
        assertTrue(SEK200.equals(EUR20));

        assertFalse(SEK100.equals(SEK200));
    }

    @Test
    public void testAdd() {
        // add() must convert the other currency
        Money sum = SEK100.add(EUR10);
        assertEquals(Integer.valueOf(20000), sum.getAmount());
        assertEquals(SEK, sum.getCurrency());
    }

    @Test
    public void testSub() {
        // subtract() must also convert the other currency
        Money diff = SEK200.sub(EUR10);
        assertEquals(Integer.valueOf(10000), diff.getAmount());
        assertEquals(SEK, diff.getCurrency());
    }

    @Test
    public void testIsZero() {
        // zero should work regardless of currency
        assertTrue(SEK0.isZero());
        assertTrue(EUR0.isZero());
        assertFalse(SEK100.isZero());
    }

    @Test
    public void testNegate() {
        // negate just flips the sign
        Money neg = SEK100.negate();
        assertEquals(Integer.valueOf(-10000), neg.getAmount());
        assertEquals(SEK, neg.getCurrency());
    }

    @Test
    public void testCompareTo() {
        // compare by universal value
        assertEquals(0, SEK100.compareTo(EUR10));

        // SEK200 (30 universal) > SEK100 (15 universal)
        assertTrue(SEK200.compareTo(SEK100) > 0);

        // negative value test
        assertTrue(SEKn100.compareTo(SEK0) < 0);
    }
}
