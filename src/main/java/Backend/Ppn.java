package Backend;

public class Ppn extends Tax {

    public Ppn() {
        super(0.10);  // 10% ppn nya ya
    }

    @Override
    public double calculateTax(double subtotal) {
        return subtotal * taxRate;
    }
}