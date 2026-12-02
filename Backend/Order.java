package Backend;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private String orderId;
    private String customerName;
    private String cashierName;
    private LocalDate orderDate;
    private List<OrderItem> items;
    // private Tax tax;
    // private IPaymentMethod paymentMethod;

    // Constructor sesuai Class Diagram
    public Order(String orderId, String customerName, String cashierName) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.cashierName = cashierName;
        this.orderDate = LocalDate.now();
        this.items = new ArrayList<>();
    }

    public void addItem(Product product, int qty) {
        items.add(new OrderItem(product, qty));
    }

    // public double calculateTotal() {
    //     double subtotal = 0;
    //     for (OrderItem item : items) {
    //         subtotal += item.getSubtotal();
    //     }
    //     double taxAmount = (tax != null) ? tax.calculateTax(subtotal) : 0;
    //     return subtotal + taxAmount;
    // }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCashierName() {
        return cashierName;
    }

    public void setCashierName(String cashierName) {
        this.cashierName = cashierName;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    // public Tax getTax() {
    //     return tax;
    // }

    // public void setTax(Tax tax) {
    //     this.tax = tax;
    // }

    // public IPaymentMethod getPaymentMethod() {
    //     return paymentMethod;
    // }

    // public void setPaymentMethod(IPaymentMethod paymentMethod) {
    //     this.paymentMethod = paymentMethod;
    // }
}
