package com.mycompany.marketsystem;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {

    public int sell(List<CartItem> cart) throws SQLException {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cart) total = total.add(item.total());

        try (Connection con = Database.getConnection()) {
            con.setAutoCommit(false); // start the transaction
            try {
                int saleId;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO sales (total) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setBigDecimal(1, total);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        saleId = keys.getInt(1);
                    }
                }

                for (CartItem item : cart) {
                    int productId = item.product().getId();
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE products SET quantity = quantity - ? WHERE id = ? AND quantity >= ?")) {
                        ps.setInt(1, item.quantity());
                        ps.setInt(2, productId);
                        ps.setInt(3, item.quantity());
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Not enough stock: " + item.product().getName());
                        }
                    }
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO sale_items (sale_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)")) {
                        ps.setInt(1, saleId);
                        ps.setInt(2, productId);
                        ps.setInt(3, item.quantity());
                        ps.setBigDecimal(4, item.product().getPrice());
                        ps.executeUpdate();
                    }
                }
                con.commit(); // save everything
                return saleId;
            } catch (SQLException e) {
                con.rollback(); // cancel everything
                throw e;
            }
        }
    }

    public String getReceipt(int saleId) throws SQLException {
        String sql = """
                SELECT s.sale_date, s.total, p.name, si.quantity,
                       si.quantity * si.unit_price AS line_total
                FROM sales s
                JOIN sale_items si ON si.sale_id = s.id
                JOIN products p ON p.id = si.product_id
                WHERE s.id = ?""";
        StringBuilder text = new StringBuilder();
        String total = null;
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, saleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (total == null) {
                        total = rs.getString("total");
                        text.append("        MARKET SYSTEM\n");
                        text.append("Receipt #").append(saleId).append("\n");
                        text.append(rs.getString("sale_date")).append("\n");
                        text.append("------------------------------\n");
                    }
                    text.append(String.format("%-20s%10s%n",
                            rs.getInt("quantity") + " x " + rs.getString("name"),
                            rs.getString("line_total")));
                }
            }
        }
        if (total == null) return "This receipt has no items";
        text.append("------------------------------\n");
        text.append(String.format("%-20s%10s%n", "TOTAL ($)", total));
        return text.toString();
    }

    public List<Object[]> getSales() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT id, sale_date, total FROM sales ORDER BY id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{rs.getInt("id"), rs.getString("sale_date"), rs.getBigDecimal("total")});
            }
        }
        return list;
    }

    public BigDecimal getTodayTotal() throws SQLException {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COALESCE(SUM(total), 0) FROM sales WHERE DATE(sale_date) = CURDATE()");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getBigDecimal(1);
        }
    }
}