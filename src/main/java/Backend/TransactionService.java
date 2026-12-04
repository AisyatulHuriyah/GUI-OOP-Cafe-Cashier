package Backend;

import java.util.ArrayList;
import java.util.List;

public class TransactionService {

    private List<Order> orderHistory;
    private ProductService productService;

    public TransactionService(ProductService productService) {
        this.orderHistory = new ArrayList<>();
        this.productService = productService;
    }

    public boolean checkout(Order order, IPaymentMethod payment, Tax tax) {

        double total = order.calculateTotal();
        total += tax.calculateTax(total);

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