package b_Money;

public class Currency {
    private String name;
    private double rate;

    Currency(String name, Double rate) {
        this.name = name;
        this.rate = rate;
    }

    // Convert minor units → universal → minor units
    public Integer universalValue(Integer amount) {
        double major = amount / 100.0;    // convert to major (e.g., SEK)
        double universalMajor = major * rate;
        return (int)Math.round(universalMajor * 100); // back to minor
    }

    public String getName() {
        return name;
    }

    public Double getRate() {
        return rate;
    }

    // Update the exchange rate
    public void setRate(Double rate) {
        this.rate = rate;
    }

    // Convert (amount in other currency) → this currency (in minor)
    public Integer valueInThisCurrency(Integer amount, Currency othercurrency) {

        // Optimization: same currency → no conversion
        if (this == othercurrency) {
            return amount;  // same currency → no conversion
        }

        // Step 1: other amount → universal minor
        int universalMinor = othercurrency.universalValue(amount);

        // Step 2: convert universal minor → universal major
        double universalMajor = universalMinor / 100.0;

        // Step 3: universal major → this currency major
        double thisMajor = universalMajor / this.rate;

        // Step 4: convert back to minor
        return (int)Math.round(thisMajor * 100);
    }
}
