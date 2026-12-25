package com.mycompany.marketsystem;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;

public class MarketFrame extends JFrame {
    private static final Color GREEN = new Color(22, 130, 93);
    private static final Color RED = new Color(200, 55, 55);
    private static final int LOW_STOCK = 15;

    private final ProductDAO products = new ProductDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Price ($)", "Stock"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }

        @Override
        public Class<?> getColumnClass(int col) {
            return switch (col) {
                case 1 -> String.class;
                case 2 -> BigDecimal.class;
                default -> Integer.class;
            };
        }
    };
    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private final JTextField search = new JTextField(18);

    public MarketFrame() {
        setTitle("Market System");
        setSize(900, 580);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        add(createHeader(), BorderLayout.NORTH);
        add(createTable(), BorderLayout.CENTER);
        add(createButtons(), BorderLayout.SOUTH);
        loadProducts();
    }

    private JPanel createHeader() {
        JLabel title = new JLabel("Market System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setForeground(Color.WHITE);

        search.putClientProperty("JTextField.placeholderText", "Search products...");
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filter(); }
            @Override public void removeUpdate(DocumentEvent e) { filter(); }
            @Override public void changedUpdate(DocumentEvent e) { filter(); }
        });

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(GREEN);
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        header.add(title, BorderLayout.WEST);
        header.add(search, BorderLayout.EAST);
        return header;
    }

    private JScrollPane createTable() {
        table.setRowSorter(sorter);
        table.setRowHeight(38);
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(table.getFont().deriveFont(Font.BOLD));
        table.getColumnModel().getColumn(0).setMaxWidth(80);

        DefaultTableCellRenderer stock = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                if (!selected) {
                    setForeground((int) value <= LOW_STOCK ? RED : t.getForeground());
                }
                return this;
            }
        };
        stock.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(3).setCellRenderer(stock);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(16, 24, 0, 24));
        return scroll;
    }

    private JPanel createButtons() {
        JButton addBtn = createButton("Add product", GREEN);
        JButton deleteBtn = createButton("Delete", RED);
        addBtn.addActionListener(e -> addProduct());
        deleteBtn.addActionListener(e -> deleteProduct());

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 14));
        panel.add(deleteBtn);
        panel.add(addBtn);
        JButton salesBtn = createButton("Sales", Color.DARK_GRAY);
JButton sellBtn = createButton("Sell", new Color(35, 95, 190));
salesBtn.addActionListener(e -> new SalesDialog(this).setVisible(true));
sellBtn.addActionListener(e -> {
    new SellDialog(this).setVisible(true);
    loadProducts();
});
panel.add(salesBtn);
panel.add(sellBtn);
        return panel;
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.setPreferredSize(new Dimension(135, 40));
        return button;
    }

    private void filter() {
        String text = search.getText().trim();
        sorter.setRowFilter(text.isEmpty() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(text), 1));
    }

    private void loadProducts() {
        try {
            model.setRowCount(0);
            for (Product p : products.getAll()) {
                model.addRow(new Object[]{p.getId(), p.getName(), p.getPrice(), p.getQuantity()});
            }
        } catch (SQLException e) {
            message("Database error: " + e.getMessage());
        }
    }

    private void addProduct() {
        JTextField name = new JTextField();
        JTextField price = new JTextField();
        JTextField quantity = new JTextField();
        JComboBox<String> category = new JComboBox<>(new String[]{"Drinks", "Bakery", "Dairy"});
        Object[] form = {"Name", name, "Price", price, "Quantity", quantity, "Category", category};

        int answer = JOptionPane.showConfirmDialog(this, form, "Add product",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;

        try {
            products.add(name.getText().trim(),
                    new BigDecimal(price.getText().trim()),
                    Integer.parseInt(quantity.getText().trim()),
                    category.getSelectedIndex() + 1);
            loadProducts();
        } catch (NumberFormatException e) {
            message("Please enter valid numbers");
        } catch (SQLException e) {
            message("Could not add: " + e.getMessage());
        }
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();
        if (row == -1) {
            message("Select a product first");
            return;
        }
        int id = (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
        try {
            products.delete(id);
            loadProducts();
        } catch (SQLIntegrityConstraintViolationException e) {
            message("Not allowed: this product is on a receipt");
        } catch (SQLException e) {
            message("Database error: " + e.getMessage());
        }
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(this, text);
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new MarketFrame().setVisible(true));
    }
}