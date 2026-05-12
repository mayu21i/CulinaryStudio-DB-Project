package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import com.culinary.UI.ThemeHelper;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class DeliveryPanel extends JPanel {

    private final JTextField txtSupplierID    = ThemeHelper.makeField();
    private final JTextField txtDeliveryDate  = ThemeHelper.makeField();
    private final JTextField txtIngredientID  = ThemeHelper.makeField();
    private final JTextField txtQuantity      = ThemeHelper.makeField();
    private final JTextField txtExpiryDate    = ThemeHelper.makeField();
    private final JTextArea  outputArea       = ThemeHelper.makeOutputArea();

    public DeliveryPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(ThemeHelper.BG_MAIN);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(ThemeHelper.makeTitle("📦  Deliveries & Batches"), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildOutputSection(), BorderLayout.SOUTH);
    }

    private JPanel buildForm() {
        JPanel p = titledPanel("Add Delivery + Ingredient Batch");
        GridBagConstraints gc = defaultGC();
        addRow(p, gc, 0, "Supplier ID:",                  txtSupplierID);
        addRow(p, gc, 1, "Delivery Date (YYYY-MM-DD):",   txtDeliveryDate);
        addRow(p, gc, 2, "Ingredient ID:",                txtIngredientID);
        addRow(p, gc, 3, "Quantity:",                     txtQuantity);
        addRow(p, gc, 4, "Expiration Date (YYYY-MM-DD):", txtExpiryDate);
        JButton btnAdd = ThemeHelper.makeButton("Add Delivery & Batch");
        btnAdd.addActionListener(e -> addDelivery());
        gc.gridx = 0; gc.gridy = 5; gc.gridwidth = 2; gc.insets = new Insets(14, 10, 6, 10);
        p.add(btnAdd, gc);
        return p;
    }

    private JPanel buildOutputSection() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(ThemeHelper.BG_MAIN);
        JButton btnView = ThemeHelper.makeButton("View All Deliveries");
        btnView.addActionListener(e -> viewDeliveries());
        p.add(btnView, BorderLayout.NORTH);
        p.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        return p;
    }

    private void addDelivery() {
        String sqlDelivery = "INSERT INTO IngredientDelivery (SupplierID, DeliveryDate) VALUES (?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlDelivery, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, Integer.parseInt(txtSupplierID.getText()));
            ps.setDate(2, Date.valueOf(txtDeliveryDate.getText()));
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int deliveryID = keys.getInt(1);
                String sqlBatch = "INSERT INTO IngredientBatch (DeliveryID, IngredientID, Quantity, ExpirationDate) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps2 = conn.prepareStatement(sqlBatch)) {
                    ps2.setInt(1, deliveryID);
                    ps2.setInt(2, Integer.parseInt(txtIngredientID.getText()));
                    ps2.setDouble(3, Double.parseDouble(txtQuantity.getText()));
                    ps2.setDate(4, Date.valueOf(txtExpiryDate.getText()));
                    ps2.executeUpdate();
                }
            }
            outputArea.setText("✅ Delivery and batch added successfully.");
            txtSupplierID.setText(""); txtDeliveryDate.setText(""); txtIngredientID.setText("");
            txtQuantity.setText(""); txtExpiryDate.setText("");
        } catch (Exception e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void viewDeliveries() {
        StringBuilder sb = new StringBuilder();
        String sql = "SELECT id.DeliveryID, s.Name AS Supplier, id.DeliveryDate, " +
                "i.Name AS Ingredient, ib.Quantity, ib.ExpirationDate " +
                "FROM IngredientDelivery id " +
                "JOIN Supplier s ON id.SupplierID = s.SupplierID " +
                "JOIN IngredientBatch ib ON id.DeliveryID = ib.DeliveryID " +
                "JOIN Ingredient i ON ib.IngredientID = i.IngredientID " +
                "ORDER BY id.DeliveryDate DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                sb.append(String.format("DeliveryID: %d | Supplier: %-15s | Date: %s | Ingredient: %-15s | Qty: %.2f | Expires: %s%n",
                        rs.getInt("DeliveryID"), rs.getString("Supplier"), rs.getDate("DeliveryDate"),
                        rs.getString("Ingredient"), rs.getDouble("Quantity"), rs.getDate("ExpirationDate")));
            outputArea.setText(sb.length() > 0 ? sb.toString() : "No deliveries found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private JPanel titledPanel(String title) {
        JPanel p = new JPanel(new GridBagLayout()); p.setBackground(ThemeHelper.BG_MAIN);
        p.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(ThemeHelper.BORDER_COLOR),
                title, 0, 0, ThemeHelper.FONT_LABEL, ThemeHelper.ACCENT_DARK)); return p;
    }
    private GridBagConstraints defaultGC() {
        GridBagConstraints gc = new GridBagConstraints(); gc.fill = GridBagConstraints.HORIZONTAL; gc.insets = new Insets(6, 10, 6, 10); return gc;
    }
    private void addRow(JPanel p, GridBagConstraints gc, int row, String label, JTextField field) {
        gc.gridwidth = 1; gc.gridx = 0; gc.gridy = row; gc.weightx = 0.4; p.add(ThemeHelper.makeLabel(label), gc);
        gc.gridx = 1; gc.weightx = 0.6; p.add(field, gc);
    }
}
