package Backend;

public interface IPaymentMethod {
    boolean pay(double amount);
    String getMethodName();
}