package src.dao;
 
import src.model.Product;
import src.db.DatabaseConnection;
 
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
 
import javax.swing.JOptionPane;
 
public class ProductDAO {
 
    // ===== Get all products =====
    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products";
 
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
 
            while (rs.next()) {
                Product p = new Product();
                p.setId(rs.getInt("id"));
                p.setName(rs.getString("name"));
                p.setCategoryId(rs.getInt("category_id"));
                p.setBrandId(rs.getInt("brand_id"));
                p.setSupplierId(rs.getInt("supplier_id"));
                p.setUnit(rs.getString("unit"));
                p.setPrice(rs.getDouble("price"));
                p.setQuantity(rs.getInt("quantity"));
                p.setDateAdded(toLocalDate(rs.getDate("date_added")));
 
                list.add(p);
            }
 
        } catch (SQLException e) {
            e.printStackTrace();
        }
 
        return list;
    }
 
    // ===== Add a new product =====
    public boolean addProduct(Product p) {
        String sql = "INSERT INTO products(name, category_id, brand_id, supplier_id, unit, price, quantity, date_added) " +
                     "VALUES(?, ?, ?, ?, ?, ?, ?, ?)";
 
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
 
            ps.setString(1, p.getName());
            ps.setInt(2, p.getCategoryId());
            ps.setInt(3, p.getBrandId());
            ps.setInt(4, p.getSupplierId());
            ps.setString(5, p.getUnit());
            ps.setDouble(6, p.getPrice());
            ps.setInt(7, p.getQuantity());
            ps.setDate(8, toSqlDate(p.getDateAdded()));
 
            return ps.executeUpdate() > 0;
 
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
 
    // ===== Update product =====
    public boolean updateProduct(Product p) {
        String sql = "UPDATE products SET name=?, category_id=?, brand_id=?, supplier_id=?, unit=?, price=?, quantity=?, date_added=? " +
                     "WHERE id=?";
 
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
 
            ps.setString(1, p.getName());
            ps.setInt(2, p.getCategoryId());
            ps.setInt(3, p.getBrandId());
            ps.setInt(4, p.getSupplierId());
            ps.setString(5, p.getUnit());
            ps.setDouble(6, p.getPrice());
            ps.setInt(7, p.getQuantity());
            ps.setDate(8, toSqlDate(p.getDateAdded()));
            ps.setInt(9, p.getId());
 
            return ps.executeUpdate() > 0;
 
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
 
    // ===== Delete product =====
    public boolean deleteProduct(int id) {
        String sql = "DELETE FROM products WHERE id=?";
 
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
 
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
 
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
 
    // ===== Get product by ID (optional helper) =====
    public Product getProductById(int id) {
        String sql = "SELECT * FROM products WHERE id=?";
 
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
 
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Product p = new Product();
                p.setId(rs.getInt("id"));
                p.setName(rs.getString("name"));
                p.setCategoryId(rs.getInt("category_id"));
                p.setBrandId(rs.getInt("brand_id"));
                p.setSupplierId(rs.getInt("supplier_id"));
                p.setUnit(rs.getString("unit"));
                p.setPrice(rs.getDouble("price"));
                p.setQuantity(rs.getInt("quantity"));
                p.setDateAdded(toLocalDate(rs.getDate("date_added")));
                return p;
            }
 
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
 
public List<Product> searchProducts(String keyword) {
    List<Product> list = new ArrayList<>();
 
    String sql = "SELECT * FROM products WHERE name LIKE ?";
 
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
 
        ps.setString(1, "%" + keyword.trim() + "%");
 
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Product p = new Product();
 
                p.setId(rs.getInt("id"));
                p.setName(rs.getString("name"));
                p.setCategoryId(rs.getInt("category_id"));
                p.setBrandId(rs.getInt("brand_id"));
                p.setSupplierId(rs.getInt("supplier_id"));
                p.setUnit(rs.getString("unit"));
                p.setPrice(rs.getDouble("price"));
                p.setQuantity(rs.getInt("quantity"));
 
                java.sql.Date date = rs.getDate("date_added");
                p.setDateAdded(
                    date != null ? date.toLocalDate() : null
                );
 
                list.add(p);
            }
        }
 
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
            null,
            "Unable to search products: " + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
 
    return list;
}
 
    // ===== Date helpers (safe when the date is empty) =====
    private LocalDate toLocalDate(Date date) {
        return date != null ? date.toLocalDate() : null;
    }

    private Date toSqlDate(LocalDate date) {
        return date != null ? Date.valueOf(date) : null;
    }

}
