package Backend;

public class QRISPayment implements IPaymentMethod {
    private String eWallet;

    public QRISPayment(String eWallet) {
        this.eWallet = eWallet;
    }

    @Override
    public boolean pay(double amount) {
        return amount > 0 && eWallet != null && !eWallet.trim().isEmpty();
    }

    @Override
    public String getMethodName() {
        return "QRIS";
    }

    public String geteWallet() {
        return eWallet;
    }

    public void seteWallet(String eWallet) {
        this.eWallet = eWallet;
    }
}