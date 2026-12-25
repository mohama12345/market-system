package com.mycompany.marketsystem;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SellDialog extends JDialog {
    private final List<CartItem> cart = new ArrayList<>();
    private final JComboBox<Product> productBox = new JComboBox<>();
    private final JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Product", "Quantity", "Price", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel totalLabel = new JLabel("Total: $0.00");

    public SellDialog(JFrame owner) {
        super(owner, "New sale", true);
        setSize(680, 460);
        setLocationRelativeTo(owner);

        JButton addBtn = new JButton("Add to cart");
        JButton removeBtn = new JButton("Remove");
        JButton finishBtn = new JButton("Complete sale");
        addBtn.addActionListener(e -> addToCart());
        removeBtn.addActionListener(e -> removeFromCart());
        finishBtn.addActionListener(e -> completeSale());

        JPanel top = new JPanel();
        top.add(productBox);
        top.add(quantity);
        top.add(addBtn);

        table.setRowHeight(32);
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 20f));

        JPanel right = new JPanel();
        right.add(removeBtn);
        right.add(finishBtn);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        bottom.add(totalLabel, BorderLayout.WEST);
        bottom.add(right, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        try {
            for (Product p : new ProductDAO().getAll()) productBox.addItem(p);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(owner, "Database error: " + e.getMessage());
        }
    }

    private void addToCart() {
        Product p = (Product) productBox.getSelectedItem();
        if (p == null) return;
        int wanted = (int) quantity.getValue();
        int index = -1;
        for (int i = 0; i < cart.size(); i++) {
            if (cart.get(i).product().getId() == p.getId()) {
                index = i;
                wanted += cart.get(i).quantity();
            }
        }
        if (wanted > p.getQuantity()) {
            JOptionPane.showMessageDialog(this, "Only " + p.getQuantity() + " left in stock");
            return;
        }
        if (index == -1) cart.add(new CartItem(p, wanted));
        else cart.set(index, new CartItem(p, wanted));
        refreshCart();
    }

    private void removeFromCart() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        cart.remove(row);
        refreshCart();
    }

    private void refreshCart() {
        model.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cart) {
            model.addRow(new Object[]{item.product().getName(), item.quantity(),
                item.product().getPrice(), item.total()});
            total = total.add(item.total());
        }
        totalLabel.setText("Total: $" + total);
    }

    private void completeSale() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "The cart is empty");
            return;
        }
        try {
            int saleId = new SaleDAO().sell(cart);
            dispose();
            SalesDialog.showReceipt(getOwner(), saleId);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Sale cancelled: " + e.getMessage());
        }
    }
}