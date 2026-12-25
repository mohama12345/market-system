package com.mycompany.marketsystem;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public List<Product> getAll() throws SQLException {
        List<Product> list = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM products");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getBigDecimal("price"),
                        rs.getInt("quantity"),
                        rs.getInt("category_id")));
            }
        }
        return list;
    }

    public void add(String name, BigDecimal price, int quantity, int categoryId) throws SQLException {
        String sql = "INSERT INTO products (name, price, quantity, category_id) VALUES (?, ?, ?, ?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setBigDecimal(2, price);
            ps.setInt(3, quantity);
            ps.setInt(4, categoryId);
            ps.executeUpdate();
        }
    }
public void delete(int id) throws SQLException {
    String sql = "DELETE FROM products WHERE id = ?";
    try (Connection con = Database.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, id);
        int rows = ps.executeUpdate();
        System.out.println(rows == 0 ? "Product not found" : "Product deleted");
    }
}
    
   
    

    // YOUR TURN: write delete(int id) here
}