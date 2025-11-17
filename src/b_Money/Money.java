package b_Money;

public class Money implements Comparable<Money> {
    private int amount;          // minor units (öre)
    private Currency currency;

    Money(Integer amount, Currency currency) {
        this.amount = amount;
        this.currency = currency;
    }

    public Integer getAmount() {
        return amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    // Format money
    @Override
    public String toString() {
        int major = amount / 100;
        int minor = Math.abs(amount % 100);
        return String.format("%d.%02d %s", major, minor, currency.getName());
    }

    // Convert this money to universal value using the currency rate
    public Integer universalValue() {
        return currency.universalValue(amount);
    }

    // Compare money values using universal value
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Money)) return false;
        Money o = (Money) other;
        return this.universalValue().equals(o.universalValue());
    }

    // Add another money value (converted if currencies differ)
    public Money add(Money other) {
        if (this.currency == other.currency) {
            // same currency → no conversion
            return new Money(this.amount + other.amount, this.currency);
        }

        int converted = this.currency.valueInThisCurrency(other.amount, other.currency);
        return new Money(this.amount + converted, this.currency);
    }

    // Subtract another money value (converted if currencies differ)
    public Money sub(Money other) {
        if (this.currency == other.currency) {
            return new Money(this.amount - other.amount, this.currency);
        }

        int converted = this.currency.valueInThisCurrency(other.amount, other.currency);
        return new Money(this.amount - converted, this.currency);
    }

    // Check if amount is zero
    public Boolean isZero() {
        return amount == 0;
    }

    // Return the negated value of this money
    public Money negate() {
        return new Money(-amount, currency);
    }

    // Compare two money objects using universal value
    @Override
    public int compareTo(Money other) {
        return this.universalValue().compareTo(other.universalValue());
    }
}
