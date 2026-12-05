package Backend;

public abstract class Tax {
    protected double taxRate;

    public Tax(double taxRate) {
        this.taxRate = taxRate;
    }

    public abstract double calculateTax(double subtotal);
}