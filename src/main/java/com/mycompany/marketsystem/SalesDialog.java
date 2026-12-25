package com.mycompany.marketsystem;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SalesDialog extends JDialog {

    public SalesDialog(JFrame owner) {
        super(owner, "Sales", true);
        setSize(560, 420);
        setLocationRelativeTo(owner);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Receipt", "Date", "Total ($)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(32);
        JLabel today = new JLabel();
        today.setFont(today.getFont().deriveFont(Font.BOLD, 20f));
        today.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        try {
            SaleDAO sales = new SaleDAO();
            for (Object[] row : sales.getSales()) model.addRow(row);
            today.setText("Today's sales: $" + sales.getTodayTotal());
        } catch (SQLException e) {
            today.setText("Database error: " + e.getMessage());
        }

        JButton showBtn = new JButton("Show receipt");
        showBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) showReceipt(this, (int) model.getValueAt(row, 0));
        });
        JPanel bottom = new JPanel();
        bottom.add(showBtn);

        add(today, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    static void showReceipt(Component parent, int saleId) {
        try {
            JTextArea area = new JTextArea(new SaleDAO().getReceipt(saleId));
            area.setEditable(false);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
            JOptionPane.showMessageDialog(parent, area, "Receipt", JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent, "Database error: " + e.getMessage());
        }
    }
}