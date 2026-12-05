package Backend;

public class CashPayment implements IPaymentMethod {
    private double cashReceived;

    public CashPayment(double cashReceived) {
        this.cashReceived = cashReceived;
    }

    @Override
    public boolean pay(double amount) {
        if (amount < 0) {
            return false;
        }
        return cashReceived >= amount;
    }

    @Override
    public String getMethodName() {
        return "Cash";
    }

    public double getCashReceived() {
        return cashReceived;
    }

    public void setCashReceived(double cashReceived) {
        this.cashReceived = cashReceived;
    }

    public double getChange(double amount) {
        if (!pay(amount)) {
            return 0.0;
        }
        return cashReceived - amount;
    }
}