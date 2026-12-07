package Backend;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

public class TransactionService {

    public boolean checkout(Order order, IPaymentMethod payment, Tax tax) {
        order.setTax(tax);
        order.setPaymentMethod(payment);

        double total = order.calculateTotal();
        if (!payment.pay(total)) {
            return false;
        }

        String sqlOrder = "insert into orders "
                + "(order_id, customer_name, cashier_name, order_date, tax_id, "
                + "payment_method_name, cash_received, e_wallet, total_amount) "
                + "values (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlItem = "insert into order_items (order_id, product_id, quantity, unit_price) values (?, ?, ?, ?)";
        String sqlStock = "update products set stock = stock - ? where id = ? and stock >= ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) return false;

            conn.setAutoCommit(false);

            Long taxId = (tax != null) ? getTaxId(conn, "PPN") : null;

            try (PreparedStatement psOrder = conn.prepareStatement(sqlOrder)) {
                psOrder.setString(1, order.getOrderId());
                psOrder.setString(2, order.getCustomerName());
                psOrder.setString(3, order.getCashierName());
                psOrder.setDate(4, Date.valueOf(order.getOrderDate()));

                if (taxId != null) {
                    psOrder.setLong(5, taxId);
                } else {
                    psOrder.setNull(5, Types.BIGINT);
                }

                psOrder.setString(6, payment.getMethodName());

                if (payment instanceof CashPayment) {
                    double cashReceived = total + ((CashPayment) payment).getChange(total);
                    psOrder.setDouble(7, cashReceived);
                    psOrder.setNull(8, Types.VARCHAR);
                } else if (payment instanceof QRISPayment) {
                    psOrder.setNull(7, Types.DECIMAL);
                    psOrder.setString(8, ((QRISPayment) payment).geteWallet());
                } else {
                    psOrder.setNull(7, Types.DECIMAL);
                    psOrder.setNull(8, Types.VARCHAR);
                }

                psOrder.setDouble(9, total);
                psOrder.executeUpdate();
            }

            try (PreparedStatement psItem = conn.prepareStatement(sqlItem);
                 PreparedStatement psStock = conn.prepareStatement(sqlStock)) {

                for (OrderItem item : order.getItems()) {
                    psItem.setString(1, order.getOrderId());
                    psItem.setString(2, item.getProduct().getId());
                    psItem.setInt(3, item.getQuantity());
                    psItem.setDouble(4, item.getUnitPrice());
                    psItem.executeUpdate();

                    psStock.setInt(1, item.getQuantity());
                    psStock.setString(2, item.getProduct().getId());
                    psStock.setInt(3, item.getQuantity());
                    int updated = psStock.executeUpdate();
                    if (updated == 0) {
                        throw new SQLException("Stok tidak mencukupi untuk produk " + item.getProduct().getName());
                    }

                    item.getProduct().reduceStock(item.getQuantity());
                }
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            System.out.println("Error checkout: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.out.println("Rollback failed: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.out.println("Close connection failed: " + e.getMessage());
                }
            }
        }
    }

    private Long getTaxId(Connection conn, String taxName) {
        String sql = "select id from taxes where tax_name = ? limit 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, taxName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("id");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error getTaxId: " + e.getMessage());
        }
        return null;
    }

    public ArrayList<Order> getHistory() {
        ArrayList<Order> history = new ArrayList<>();
        String sqlOrders = "select order_id, customer_name, cashier_name, order_date, tax_id "
                         + "from orders order by order_date desc, order_id desc";
        String sqlItems = "select oi.product_id, coalesce(p.name, oi.product_id) as product_name, "
                        + "oi.quantity, oi.unit_price, coalesce(p.stock, 0) as stock "
                        + "from order_items oi left join products p on oi.product_id = p.id "
                        + "where oi.order_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return history;

            try (PreparedStatement psOrders = conn.prepareStatement(sqlOrders);
                 ResultSet rsOrders = psOrders.executeQuery()) {

                while (rsOrders.next()) {
                    Order order = new Order(
                        rsOrders.getString("order_id"),
                        rsOrders.getString("customer_name"),
                        rsOrders.getString("cashier_name")
                    );

                    Date sqlDate = rsOrders.getDate("order_date");
                    if (sqlDate != null) {
                        order.setOrderDate(sqlDate.toLocalDate());
                    }

                    if (rsOrders.getObject("tax_id") != null) {
                        order.setTax(new Ppn());
                    }

                    try (PreparedStatement psItems = conn.prepareStatement(sqlItems)) {
                        psItems.setString(1, order.getOrderId());
                        try (ResultSet rsItems = psItems.executeQuery()) {
                            while (rsItems.next()) {
                                Product prod = new Product(
                                    rsItems.getString("product_id"),
                                    rsItems.getString("product_name"),
                                    rsItems.getDouble("unit_price"),
                                    rsItems.getInt("stock")
                                );
                                order.addItem(prod, rsItems.getInt("quantity"));
                            }
                        }
                    }

                    history.add(order);
                }
            }
        } catch (Exception e) {
            System.out.println("Error getHistory: " + e.getMessage());
        }
        return history;
    }

    public String generateNextOrderId() {
        String sql = "select order_id from orders";
        int maxNo = 0;

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return "ORD-001";

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    String id = rs.getString("order_id");
                    if (id != null && id.startsWith("ORD-")) {
                        try {
                            int num = Integer.parseInt(id.substring(4));
                            if (num > maxNo) maxNo = num;
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error generateNextOrderId: " + e.getMessage());
        }
        return String.format("ORD-%03d", maxNo + 1);
    }
}