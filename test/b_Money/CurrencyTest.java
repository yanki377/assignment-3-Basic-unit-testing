package b_Money;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class CurrencyTest {
    Currency SEK, DKK, EUR;

    @Before
    public void setUp() throws Exception {
        // Rates are universal reference values
        SEK = new Currency("SEK", 0.15);
        DKK = new Currency("DKK", 0.20);
        EUR = new Currency("EUR", 1.50);
    }

    @Test
    public void testGetName() {
        // currency name must be stored correctly

        assertEquals("SEK", SEK.getName());
        assertEquals("DKK", DKK.getName());
    }

    @Test
    public void testGetRate() {
        // currency rate must be returned correctly

        assertEquals(0.15, SEK.getRate(), 0.0001);
        assertEquals(0.20, DKK.getRate(), 0.0001);
    }

    @Test
    public void testSetRate() {
        // setRate must update internal rate

        SEK.setRate(0.50);
        assertEquals(0.50, SEK.getRate(), 0.0001);

        DKK.setRate(0.10);
        assertEquals(0.10, DKK.getRate(), 0.0001);
    }

    @Test
    public void testGlobalValue() {
        assertEquals(1500, (int)SEK.universalValue(10000));
        assertEquals(3000, (int)DKK.universalValue(15000));
    }


    @Test
    public void testValueInThisCurrency() {
        // Convert 100 DKK → SEK
        // universal = 100 * 0.20 = 20
        // in SEK = 20 / 0.15 = 133.33 → integer = 13333
        int converted = SEK.valueInThisCurrency(10000, DKK); 
        assertEquals(13333, converted);

        // Convert 10 EUR → DKK
        // universal = 10 * 1.5 = 15
        // in DKK = 15 / 0.20 = 75 → 7500
        assertEquals(7500, (int) DKK.valueInThisCurrency(1000, EUR));
    }
}
