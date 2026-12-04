package Backend;

import java.util.ArrayList;
import java.util.List;

public class ProductService {

    private List<Product> products;

    public ProductService() {
        this.products = new ArrayList<>();
    }

    public void addProduct(Product p) {
        products.add(p);
    }

    public void updateProduct(String id, double price, int stock) {
        for (Product product : products) {
            if (product.getId().equals(id)) {
                product.setPrice(price);
                product.setStock(stock);
                return;
            }
        }

        System.out.println("Product not found.");
    }

    public void deleteProduct(String id) {
        products.removeIf(product -> product.getId().equals(id));
    }

    public List<Product> getAll() {
        return products;
    }
}