package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import com.culinary.UI.ThemeHelper;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class SupplierPanel extends JPanel {

    private final JTextField txtName        = ThemeHelper.makeField();
    private final JTextField txtContact     = ThemeHelper.makeField();
    private final JTextField txtLocation    = ThemeHelper.makeField();
    private final JTextField txtUpdateID    = ThemeHelper.makeField();
    private final JTextField txtNewContact  = ThemeHelper.makeField();
    private final JTextField txtDeleteID    = ThemeHelper.makeField();
    private final JTextArea  outputArea     = ThemeHelper.makeOutputArea();

    public SupplierPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(ThemeHelper.BG_MAIN);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(ThemeHelper.makeTitle("🚚  Supplier Management"), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildOutputSection(), BorderLayout.SOUTH);
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 0));
        panel.setBackground(ThemeHelper.BG_MAIN);

        JPanel left = titledPanel("Add New Supplier");
        GridBagConstraints gc = defaultGC();
        addRow(left, gc, 0, "Name:",         txtName);
        addRow(left, gc, 1, "Contact Info:", txtContact);
        addRow(left, gc, 2, "Location:",     txtLocation);
        JButton btnAdd = ThemeHelper.makeButton("Add Supplier");
        btnAdd.addActionListener(e -> addSupplier());
        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2; gc.insets = new Insets(14, 10, 6, 10);
        left.add(btnAdd, gc);

        JPanel right = titledPanel("Update / Delete");
        gc = defaultGC();
        addRow(right, gc, 0, "Supplier ID to Update:", txtUpdateID);
        addRow(right, gc, 1, "New Contact Info:",       txtNewContact);
        JButton btnU = ThemeHelper.makeButton("Update Contact");
        btnU.addActionListener(e -> updateSupplier());
        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2; gc.insets = new Insets(10, 10, 16, 10);
        right.add(btnU, gc);
        JSeparator sep = new JSeparator(); sep.setForeground(ThemeHelper.BORDER_COLOR);
        gc.gridy = 3; gc.insets = new Insets(0, 10, 10, 10); right.add(sep, gc);
        addRow(right, gc, 4, "Supplier ID to Delete:", txtDeleteID);
        JButton btnD = ThemeHelper.makeButton("Delete Supplier");
        btnD.setBackground(new Color(180, 60, 60));
        btnD.addActionListener(e -> deleteSupplier());
        gc.gridy = 5; gc.insets = new Insets(10, 10, 6, 10); right.add(btnD, gc);

        panel.add(left); panel.add(right);
        return panel;
    }

    private JPanel buildOutputSection() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(ThemeHelper.BG_MAIN);
        JButton btnView = ThemeHelper.makeButton("View All Suppliers");
        btnView.addActionListener(e -> viewSuppliers());
        p.add(btnView, BorderLayout.NORTH);
        p.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        return p;
    }

    private void addSupplier() {
        String sql = "INSERT INTO Supplier (Name, ContactInfo, Location) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtName.getText()); ps.setString(2, txtContact.getText()); ps.setString(3, txtLocation.getText());
            ps.executeUpdate();
            outputArea.setText("✅ Supplier added successfully.");
            txtName.setText(""); txtContact.setText(""); txtLocation.setText("");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void viewSuppliers() {
        StringBuilder sb = new StringBuilder();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Supplier")) {
            while (rs.next())
                sb.append(String.format("ID: %d | Name: %-20s | Contact: %-30s | Location: %s%n",
                        rs.getInt("SupplierID"), rs.getString("Name"), rs.getString("ContactInfo"), rs.getString("Location")));
            outputArea.setText(sb.length() > 0 ? sb.toString() : "No suppliers found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void updateSupplier() {
        String sql = "UPDATE Supplier SET ContactInfo = ? WHERE SupplierID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtNewContact.getText()); ps.setInt(2, Integer.parseInt(txtUpdateID.getText()));
            outputArea.setText(ps.executeUpdate() > 0 ? "✅ Supplier updated." : "⚠️ Supplier not found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void deleteSupplier() {
        String sql = "DELETE FROM Supplier WHERE SupplierID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtDeleteID.getText()));
            outputArea.setText(ps.executeUpdate() > 0 ? "✅ Supplier deleted." : "⚠️ Supplier not found.");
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
