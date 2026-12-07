package Backend;

import java.util.ArrayList;
import java.util.List;

public class TransactionService {

    private List<Order> orderHistory;

    public TransactionService() {
        this.orderHistory = new ArrayList<>();
    }

    public boolean checkout(Order order, IPaymentMethod payment, Tax tax) {
        order.setTax(tax);
        order.setPaymentMethod(payment);

        double total = order.calculateTotal();

        if (payment.pay(total)) {
            for (OrderItem item : order.getItems()) {
                item.getProduct().reduceStock(item.getQuantity());
            }

            orderHistory.add(order);
            return true;
        }

        return false;
    }

    public List<Order> getHistory() {
        return orderHistory;
    }
}