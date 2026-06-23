package business;

import jdbc.DatabaseConnection;
import model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductManager {

    // Helper doc du lieu ResultSet tra ve thanh Object
    private Product extractProductFromResultSet(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getDouble("price"),
                rs.getString("title"),
                rs.getDate("created"),
                rs.getString("catalog"),
                rs.getInt("status")
        );
    }

    public List<Product> getAllProducts() throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM get_all_products()";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) list.add(extractProductFromResultSet(rs));
        }
        return list;
    }

    // Su dung Transaction cho thao tac them
    public void addProduct(Product p) throws SQLException {
        String sql = "CALL add_product(?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Bat dau transaction
            try (CallableStatement stmt = conn.prepareCall(sql)) {
                stmt.setString(1, p.getName());
                stmt.setDouble(2, p.getPrice());
                stmt.setString(3, p.getTitle());
                stmt.setDate(4, p.getCreatedDate());
                stmt.setString(5, p.getCatalog());
                stmt.setInt(6, p.getStatus());
                stmt.execute();

                conn.commit(); // Hoan thanh transaction
            } catch (SQLException ex) {
                conn.rollback(); // Rollback neu co loi
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Su dung Transaction cho thao tac cap nhat
    public void updateProduct(Product p) throws SQLException {
        String sql = "CALL update_product(?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (CallableStatement stmt = conn.prepareCall(sql)) {
                stmt.setInt(1, p.getId());
                stmt.setString(2, p.getName());
                stmt.setDouble(3, p.getPrice());
                stmt.setString(4, p.getTitle());
                stmt.setDate(5, p.getCreatedDate());
                stmt.setString(6, p.getCatalog());
                stmt.setInt(7, p.getStatus());
                stmt.execute();

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Su dung Transaction cho thao tac xoa
    public void deleteProduct(int id) throws SQLException {
        String sql = "CALL delete_product(?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (CallableStatement stmt = conn.prepareCall(sql)) {
                stmt.setInt(1, id);
                stmt.execute();

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Product> searchProductByName(String name) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM search_product_by_name(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) list.add(extractProductFromResultSet(rs));
            }
        }
        return list;
    }

    public List<Product> getProductsSortedByPrice() throws SQLException {
        List<Product> list = new ArrayList<>();
        // ket hop function get_all_products va xep hang
        String sql = "SELECT * FROM get_all_products() ORDER BY price ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) list.add(extractProductFromResultSet(rs));
        }
        return list;
    }

    public Map<String, Long> countProductByCatalog() throws SQLException {
        Map<String, Long> stats = new HashMap<>();
        String sql = "SELECT * FROM count_product_by_catalog()";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                stats.put(rs.getString("catalog_name"), rs.getLong("total_count"));
            }
        }
        return stats;
    }
}