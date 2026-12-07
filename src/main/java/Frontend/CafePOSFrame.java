package Frontend;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import Backend.CashPayment;
import Backend.IPaymentMethod;
import Backend.Order;
import Backend.OrderItem;
import Backend.Ppn;
import Backend.Product;
import Backend.ProductService;
import Backend.QRISPayment;
import Backend.Tax;
import Backend.TransactionService;

public class CafePOSFrame extends JFrame {
    private ProductService productService = new ProductService();
    private TransactionService transactionService = new TransactionService();
    private Order currentOrder;
    private int orderNo = 1;

    private JTextField txtCust = new JTextField("Guest", 10);
    private JTextField txtCashier = new JTextField("Esha", 10);
    private JComboBox<String> cmbProduct = new JComboBox<>();
    private JSpinner spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
    private DefaultTableModel cartModel = new DefaultTableModel(new String[]{"Menu", "Qty", "Price", "Subtotal"}, 0);
    private JLabel lblTotal = new JLabel("Total (+10% PPN): Rp 0");

    private DefaultTableModel menuModel = new DefaultTableModel(new String[]{"ID", "Name", "Price", "Stock"}, 0);
    private DefaultTableModel historyModel = new DefaultTableModel(new String[]{"Order ID", "Date", "Customer", "Cashier", "Total"}, 0);

    public CafePOSFrame() {
        setTitle("Cafe Cashier POS");
        setSize(820, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        productService.addProduct(new Product("P01", "Matcha Latte", 28000, 20));
        productService.addProduct(new Product("P02", "Aren Coffee", 22000, 30));
        productService.addProduct(new Product("P03", "Croissant", 25000, 15));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("1. Cashier (POS)", createPOSPanel());
        tabs.addTab("2. Manage Menu", createMenuPanel());
        tabs.addTab("3. Order History", createHistoryPanel());
        add(tabs);

        newOrder();
        refreshAll();
    }

    private JPanel createPOSPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("+ Add Item");
        btnAdd.addActionListener(e -> addItemToCart());

        top.add(new JLabel("Customer:")); top.add(txtCust);
        top.add(new JLabel("Cashier:"));  top.add(txtCashier);
        top.add(new JLabel("Menu:"));     top.add(cmbProduct);
        top.add(new JLabel("Qty:"));      top.add(spnQty);
        top.add(btnAdd);

        JTable tblCart = new JTable(cartModel);

        JPanel bottom = new JPanel(new BorderLayout());
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnReset = new JButton("Reset Order");
        JButton btnPay = new JButton("Checkout & Pay");
        btnReset.addActionListener(e -> newOrder());
        btnPay.addActionListener(e -> checkoutModal());

        btns.add(btnReset);
        btns.add(btnPay);
        bottom.add(lblTotal, BorderLayout.WEST);
        bottom.add(btns, BorderLayout.EAST);

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(tblCart), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private void newOrder() {
        currentOrder = new Order("ORD-" + orderNo, txtCust.getText(), txtCashier.getText());
        refreshCart();
    }

    private void addItemToCart() {
        int idx = cmbProduct.getSelectedIndex();
        if (idx < 0) return;

        Product selected = productService.getAll().get(idx);
        int qty = (int) spnQty.getValue();

        if (qty > selected.getStock()) {
            JOptionPane.showMessageDialog(this, "Stok tidak cukup! Sisa: " + selected.getStock());
            return;
        }
        currentOrder.addItem(selected, qty);
        refreshCart();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        double sub = 0;
        for (OrderItem item : currentOrder.getItems()) {
            sub += item.getSubtotal();
            cartModel.addRow(new Object[]{
                item.getProduct().getName(), item.getQuantity(), item.getUnitPrice(), item.getSubtotal()
            });
        }
        double totalWithTax = sub + new Ppn().calculateTax(sub);
        lblTotal.setText("Total (+10% PPN): Rp " + (int) totalWithTax);
    }

    private void checkoutModal() {
        if (currentOrder.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong!");
            return;
        }

        Order finalOrder = new Order(currentOrder.getOrderId(), txtCust.getText(), txtCashier.getText());
        for (OrderItem item : currentOrder.getItems()) {
            finalOrder.addItem(item.getProduct(), item.getQuantity());
        }

        Tax ppn = new Ppn();
        double grandTotal = finalOrder.calculateTotal() + ppn.calculateTax(finalOrder.calculateTotal());

        String[] options = {"Cash", "QRIS"};
        int choice = JOptionPane.showOptionDialog(this,
                "Total Tagihan: Rp " + (int) grandTotal + "\nPilih metode pembayaran:",
                "Checkout Payment", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);

        if (choice == -1) return;

        IPaymentMethod payment;
        if (choice == 0) { // CashPayment
            String input = JOptionPane.showInputDialog(this, "Masukkan uang tunai (Rp):");
            if (input == null) return;
            payment = new CashPayment(Double.parseDouble(input));
        } else { // QRISPayment
            String wallet = JOptionPane.showInputDialog(this, "Nama E-Wallet (GoPay/Dana/OVO):");
            if (wallet == null) return;
            payment = new QRISPayment(wallet);
        }

        if (transactionService.checkout(finalOrder, payment, ppn)) {
            finalOrder.setTax(ppn);
            finalOrder.setPaymentMethod(payment);

            String infoBayar = (payment instanceof CashPayment)
                    ? "Cash | Kembalian: Rp " + (int) ((CashPayment) payment).getChange(grandTotal)
                    : "QRIS (" + ((QRISPayment) payment).geteWallet() + ")";

            JOptionPane.showMessageDialog(this,
                    "TRANSAKSI BERHASIL!\nOrder ID: " + finalOrder.getOrderId()
                    + "\nCustomer: " + finalOrder.getCustomerName()
                    + "\nTotal: Rp " + (int) grandTotal
                    + "\nMetode: " + infoBayar,
                    "Struk Pembayaran", JOptionPane.INFORMATION_MESSAGE);

            orderNo++;
            newOrder();
            refreshAll();
        } else {
            JOptionPane.showMessageDialog(this, "Pembayaran gagal! Uang kurang atau input salah.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createMenuPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JTable tblMenu = new JTable(menuModel);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAdd = new JButton("+ Tambah Menu");
        JButton btnDel = new JButton("Hapus Menu");

        btnAdd.addActionListener(e -> {
            String id = JOptionPane.showInputDialog(this, "ID Produk (misal P04):");
            String name = JOptionPane.showInputDialog(this, "Nama Menu:");
            String price = JOptionPane.showInputDialog(this, "Harga:");
            String stock = JOptionPane.showInputDialog(this, "Stok:");
            if (id != null && name != null && price != null && stock != null) {
                productService.addProduct(new Product(id, name, Double.parseDouble(price), Integer.parseInt(stock)));
                refreshAll();
            }
        });

        btnDel.addActionListener(e -> {
            int row = tblMenu.getSelectedRow();
            if (row >= 0) {
                String id = menuModel.getValueAt(row, 0).toString();
                productService.deleteProduct(id);
                refreshAll();
            }
        });

        bottom.add(btnAdd);
        bottom.add(btnDel);
        p.add(new JScrollPane(tblMenu), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createHistoryPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.add(new JScrollPane(new JTable(historyModel)), BorderLayout.CENTER);
        return p;
    }

    private void refreshAll() {
        cmbProduct.removeAllItems();
        menuModel.setRowCount(0);
        for (Product pr : productService.getAll()) {
            cmbProduct.addItem(pr.getName() + " - Rp" + (int) pr.getPrice() + " (Stok: " + pr.getStock() + ")");
            menuModel.addRow(new Object[]{pr.getId(), pr.getName(), pr.getPrice(), pr.getStock()});
        }
        historyModel.setRowCount(0);
        for (Order o : transactionService.getHistory()) {
            historyModel.addRow(new Object[]{
                o.getOrderId(), o.getOrderDate(), o.getCustomerName(), o.getCashierName(), "Rp " + (int) o.calculateTotal()
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CafePOSFrame().setVisible(true));
    }
}