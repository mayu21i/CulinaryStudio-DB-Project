package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import com.culinary.UI.ThemeHelper;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class ChefPanel extends JPanel {

    private final JTextField txtName      = ThemeHelper.makeField();
    private final JTextField txtSpecialty = ThemeHelper.makeField();
    private final JTextField txtBio       = ThemeHelper.makeField();
    private final JTextField txtUpdateID  = ThemeHelper.makeField();
    private final JTextField txtNewSpec   = ThemeHelper.makeField();
    private final JTextField txtDeleteID  = ThemeHelper.makeField();
    private final JTextArea  outputArea   = ThemeHelper.makeOutputArea();

    public ChefPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(ThemeHelper.BG_MAIN);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(ThemeHelper.makeTitle("👨‍🍳  Chef Management"), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildOutputSection(), BorderLayout.SOUTH);
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 0));
        panel.setBackground(ThemeHelper.BG_MAIN);
        panel.add(buildLeftColumn());
        panel.add(buildRightColumn());
        return panel;
    }

    // ── INSERT ────────────────────────────────────────────────
    private JPanel buildLeftColumn() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(ThemeHelper.BG_MAIN);
        p.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ThemeHelper.BORDER_COLOR),
                "Add New Chef", 0, 0,
                ThemeHelper.FONT_LABEL, ThemeHelper.ACCENT_DARK));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 10, 6, 10);

        addRow(p, gc, 0, "Name:",      txtName);
        addRow(p, gc, 1, "Specialty:", txtSpecialty);
        addRow(p, gc, 2, "Bio:",       txtBio);

        JButton btnAdd = ThemeHelper.makeButton("Add Chef");
        btnAdd.addActionListener(e -> addChef());
        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2;
        gc.insets = new Insets(14, 10, 6, 10);
        p.add(btnAdd, gc);

        return p;
    }

    // ── UPDATE & DELETE ───────────────────────────────────────
    private JPanel buildRightColumn() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(ThemeHelper.BG_MAIN);
        p.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ThemeHelper.BORDER_COLOR),
                "Update / Delete", 0, 0,
                ThemeHelper.FONT_LABEL, ThemeHelper.ACCENT_DARK));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 10, 6, 10);

        addRow(p, gc, 0, "Chef ID to Update:", txtUpdateID);
        addRow(p, gc, 1, "New Specialty:",     txtNewSpec);

        JButton btnUpdate = ThemeHelper.makeButton("Update Specialty");
        btnUpdate.addActionListener(e -> updateChef());
        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2;
        gc.insets = new Insets(10, 10, 16, 10);
        p.add(btnUpdate, gc);

        JSeparator sep = new JSeparator();
        sep.setForeground(ThemeHelper.BORDER_COLOR);
        gc.gridy = 3; gc.insets = new Insets(0, 10, 10, 10);
        p.add(sep, gc);

        addRow(p, gc, 4, "Chef ID to Delete:", txtDeleteID);

        JButton btnDelete = ThemeHelper.makeButton("Delete Chef");
        btnDelete.setBackground(new Color(180, 60, 60));
        btnDelete.addActionListener(e -> deleteChef());
        gc.gridy = 5; gc.insets = new Insets(10, 10, 6, 10);
        p.add(btnDelete, gc);

        return p;
    }

    private JPanel buildOutputSection() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(ThemeHelper.BG_MAIN);

        JButton btnView = ThemeHelper.makeButton("View All Chefs");
        btnView.addActionListener(e -> viewChefs());

        p.add(btnView, BorderLayout.NORTH);
        p.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        return p;
    }

    // ── helpers ───────────────────────────────────────────────
    private void addRow(JPanel p, GridBagConstraints gc, int row, String label, JTextField field) {
        gc.gridwidth = 1;
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0.35;
        p.add(ThemeHelper.makeLabel(label), gc);
        gc.gridx = 1; gc.weightx = 0.65;
        p.add(field, gc);
    }

    private void addChef() {
        String sql = "INSERT INTO Chef (Name, Specialty, Bio) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtName.getText());
            ps.setString(2, txtSpecialty.getText());
            ps.setString(3, txtBio.getText());
            ps.executeUpdate();
            outputArea.setText("✅ Chef added successfully.");
            txtName.setText(""); txtSpecialty.setText(""); txtBio.setText("");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void viewChefs() {
        StringBuilder sb = new StringBuilder();
        String sql = "SELECT * FROM Chef";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                sb.append(String.format("ID: %d | Name: %-20s | Specialty: %-25s | Bio: %s%n",
                        rs.getInt("ChefID"), rs.getString("Name"),
                        rs.getString("Specialty"), rs.getString("Bio")));
            outputArea.setText(sb.length() > 0 ? sb.toString() : "No chefs found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void updateChef() {
        String sql = "UPDATE Chef SET Specialty = ? WHERE ChefID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtNewSpec.getText());
            ps.setInt(2, Integer.parseInt(txtUpdateID.getText()));
            int rows = ps.executeUpdate();
            outputArea.setText(rows > 0 ? "✅ Chef updated." : "⚠️ Chef not found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void deleteChef() {
        String sql = "DELETE FROM Chef WHERE ChefID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtDeleteID.getText()));
            int rows = ps.executeUpdate();
            outputArea.setText(rows > 0 ? "✅ Chef deleted." : "⚠️ Chef not found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }
}
