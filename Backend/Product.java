package Backend;

public class Product {

    private String id;
    private String name;
    private double price;
    private int stock;

    public Product(String id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    /**
     * Reduces the stock by the given quantity.
     * Throws IllegalArgumentException if the quantity is invalid
     * or greater than the available stock.
     */
    public void reduceStock(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }
        if (qty > stock) {
            throw new IllegalArgumentException("Insufficient stock for product: " + name);
        }
        this.stock -= qty;
    }
}