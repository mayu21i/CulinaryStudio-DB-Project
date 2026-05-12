package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import com.culinary.UI.ThemeHelper;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class KitchenPanel extends JPanel {

    private final JTextField txtName      = ThemeHelper.makeField();
    private final JTextField txtType      = ThemeHelper.makeField();
    private final JTextField txtCapacity  = ThemeHelper.makeField();
    private final JTextField txtUpdateID  = ThemeHelper.makeField();
    private final JTextField txtNewCap    = ThemeHelper.makeField();
    private final JTextField txtDeleteID  = ThemeHelper.makeField();
    private final JTextArea  outputArea   = ThemeHelper.makeOutputArea();

    public KitchenPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(ThemeHelper.BG_MAIN);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(ThemeHelper.makeTitle("🏠  Kitchen Management"), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildOutputSection(), BorderLayout.SOUTH);
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 0));
        panel.setBackground(ThemeHelper.BG_MAIN);
        panel.add(buildLeft());
        panel.add(buildRight());
        return panel;
    }

    private JPanel buildLeft() {
        JPanel p = titledPanel("Add New Kitchen");
        GridBagConstraints gc = defaultGC();
        addRow(p, gc, 0, "Name:",     txtName);
        addRow(p, gc, 1, "Type:",     txtType);
        addRow(p, gc, 2, "Capacity:", txtCapacity);
        JButton btn = ThemeHelper.makeButton("Add Kitchen");
        btn.addActionListener(e -> addKitchen());
        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2; gc.insets = new Insets(14, 10, 6, 10);
        p.add(btn, gc);
        return p;
    }

    private JPanel buildRight() {
        JPanel p = titledPanel("Update / Delete");
        GridBagConstraints gc = defaultGC();
        addRow(p, gc, 0, "Kitchen ID to Update:", txtUpdateID);
        addRow(p, gc, 1, "New Capacity:",          txtNewCap);
        JButton btnU = ThemeHelper.makeButton("Update Capacity");
        btnU.addActionListener(e -> updateKitchen());
        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2; gc.insets = new Insets(10, 10, 16, 10);
        p.add(btnU, gc);
        JSeparator sep = new JSeparator(); sep.setForeground(ThemeHelper.BORDER_COLOR);
        gc.gridy = 3; gc.insets = new Insets(0, 10, 10, 10); p.add(sep, gc);
        addRow(p, gc, 4, "Kitchen ID to Delete:", txtDeleteID);
        JButton btnD = ThemeHelper.makeButton("Delete Kitchen");
        btnD.setBackground(new Color(180, 60, 60));
        btnD.addActionListener(e -> deleteKitchen());
        gc.gridy = 5; gc.insets = new Insets(10, 10, 6, 10); p.add(btnD, gc);
        return p;
    }

    private JPanel buildOutputSection() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(ThemeHelper.BG_MAIN);
        JButton btnView = ThemeHelper.makeButton("View All Kitchens");
        btnView.addActionListener(e -> viewKitchens());
        p.add(btnView, BorderLayout.NORTH);
        p.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        return p;
    }

    private void addKitchen() {
        String sql = "INSERT INTO Kitchen (Name, Type, Capacity) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtName.getText());
            ps.setString(2, txtType.getText());
            ps.setInt(3, Integer.parseInt(txtCapacity.getText()));
            ps.executeUpdate();
            outputArea.setText("✅ Kitchen added successfully.");
            txtName.setText(""); txtType.setText(""); txtCapacity.setText("");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void viewKitchens() {
        StringBuilder sb = new StringBuilder();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Kitchen")) {
            while (rs.next())
                sb.append(String.format("ID: %d | Name: %-20s | Type: %-15s | Capacity: %d%n",
                        rs.getInt("KitchenID"), rs.getString("Name"),
                        rs.getString("Type"), rs.getInt("Capacity")));
            outputArea.setText(sb.length() > 0 ? sb.toString() : "No kitchens found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void updateKitchen() {
        String sql = "UPDATE Kitchen SET Capacity = ? WHERE KitchenID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtNewCap.getText()));
            ps.setInt(2, Integer.parseInt(txtUpdateID.getText()));
            int rows = ps.executeUpdate();
            outputArea.setText(rows > 0 ? "✅ Kitchen updated." : "⚠️ Kitchen not found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void deleteKitchen() {
        String sql = "DELETE FROM Kitchen WHERE KitchenID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtDeleteID.getText()));
            int rows = ps.executeUpdate();
            outputArea.setText(rows > 0 ? "✅ Kitchen deleted." : "⚠️ Kitchen not found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    // ── utils ──────────────────────────────────────────────────
    private JPanel titledPanel(String title) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(ThemeHelper.BG_MAIN);
        p.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ThemeHelper.BORDER_COLOR),
                title, 0, 0, ThemeHelper.FONT_LABEL, ThemeHelper.ACCENT_DARK));
        return p;
    }

    private GridBagConstraints defaultGC() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 10, 6, 10);
        return gc;
    }

    private void addRow(JPanel p, GridBagConstraints gc, int row, String label, JTextField field) {
        gc.gridwidth = 1;
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0.4;
        p.add(ThemeHelper.makeLabel(label), gc);
        gc.gridx = 1; gc.weightx = 0.6;
        p.add(field, gc);
    }
}
