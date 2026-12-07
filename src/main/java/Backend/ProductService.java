package Backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ProductService {

    public ArrayList<Product> getAll() {
        ArrayList<Product> list = new ArrayList<>();
        String sql = "select id, name, price, stock from products order by id asc";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return list;

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(new Product(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("stock")
                    ));
                }
            }
        } catch (Exception e) {
            System.out.println("Error getAll products: " + e.getMessage());
        }
        return list;
    }

    public boolean isEmpty() {
        String sql = "select count(*) from products";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            }
        } catch (Exception e) {
            System.out.println("Error check products: " + e.getMessage());
        }
        return false;
    }

    public boolean addProduct(Product p) {
        String sql = "insert into products (id, name, price, stock) values (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getId());
                ps.setString(2, p.getName());
                ps.setDouble(3, p.getPrice());
                ps.setInt(4, p.getStock());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error addProduct: " + e.getMessage());
            return false;
        }
    }

    public boolean updateProduct(Product p) {
        String sql = "update products set name = ?, price = ?, stock = ? where id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getName());
                ps.setDouble(2, p.getPrice());
                ps.setInt(3, p.getStock());
                ps.setString(4, p.getId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error updateProduct: " + e.getMessage());
            return false;
        }
    }

    public boolean updateProduct(String id, double price, int stock) {
        String sql = "update products set price = ?, stock = ? where id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, price);
                ps.setInt(2, stock);
                ps.setString(3, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error updateProduct: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteProduct(String id) {
        String sql = "delete from products where id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) return false;

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error deleteProduct: " + e.getMessage());
            return false;
        }
    }
}