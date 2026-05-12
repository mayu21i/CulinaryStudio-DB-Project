package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import com.culinary.UI.ThemeHelper;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class IngredientPanel extends JPanel {

    private final JTextField txtName     = ThemeHelper.makeField();
    private final JTextField txtUnit     = ThemeHelper.makeField();
    private final JTextField txtDeleteID = ThemeHelper.makeField();
    private final JTextArea  outputArea  = ThemeHelper.makeOutputArea();

    public IngredientPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(ThemeHelper.BG_MAIN);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(ThemeHelper.makeTitle("🌿  Ingredient Management"), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildOutputSection(), BorderLayout.SOUTH);
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 0));
        panel.setBackground(ThemeHelper.BG_MAIN);

        JPanel left = titledPanel("Add Ingredient");
        GridBagConstraints gc = defaultGC();
        addRow(left, gc, 0, "Name:",            txtName);
        addRow(left, gc, 1, "Unit (kg, g ...):", txtUnit);
        JButton btnAdd = ThemeHelper.makeButton("Add Ingredient");
        btnAdd.addActionListener(e -> addIngredient());
        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2; gc.insets = new Insets(14, 10, 6, 10);
        left.add(btnAdd, gc);

        JPanel right = titledPanel("Delete Ingredient");
        gc = defaultGC();
        addRow(right, gc, 0, "Ingredient ID to Delete:", txtDeleteID);
        JButton btnD = ThemeHelper.makeButton("Delete Ingredient");
        btnD.setBackground(new Color(180, 60, 60));
        btnD.addActionListener(e -> deleteIngredient());
        gc.gridx = 0; gc.gridy = 1; gc.gridwidth = 2; gc.insets = new Insets(14, 10, 6, 10);
        right.add(btnD, gc);

        panel.add(left); panel.add(right);
        return panel;
    }

    private JPanel buildOutputSection() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(ThemeHelper.BG_MAIN);
        JButton btnView = ThemeHelper.makeButton("View All Ingredients");
        btnView.addActionListener(e -> viewIngredients());
        p.add(btnView, BorderLayout.NORTH);
        p.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        return p;
    }

    private void addIngredient() {
        String sql = "INSERT INTO Ingredient (Name, UnitOfMeasurement) VALUES (?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtName.getText()); ps.setString(2, txtUnit.getText());
            ps.executeUpdate();
            outputArea.setText("✅ Ingredient added successfully.");
            txtName.setText(""); txtUnit.setText("");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void viewIngredients() {
        StringBuilder sb = new StringBuilder();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Ingredient")) {
            while (rs.next())
                sb.append(String.format("ID: %d | Name: %-20s | Unit: %s%n",
                        rs.getInt("IngredientID"), rs.getString("Name"), rs.getString("UnitOfMeasurement")));
            outputArea.setText(sb.length() > 0 ? sb.toString() : "No ingredients found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void deleteIngredient() {
        String sql = "DELETE FROM Ingredient WHERE IngredientID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtDeleteID.getText()));
            outputArea.setText(ps.executeUpdate() > 0 ? "✅ Ingredient deleted." : "⚠️ ID not found.");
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
