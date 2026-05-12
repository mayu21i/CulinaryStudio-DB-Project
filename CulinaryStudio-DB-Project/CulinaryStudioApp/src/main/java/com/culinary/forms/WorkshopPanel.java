
package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import com.culinary.UI.ThemeHelper;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class WorkshopPanel extends JPanel {

    private final JTextField txtTitle      = ThemeHelper.makeField();
    private final JTextField txtTechnique  = ThemeHelper.makeField();
    private final JTextField txtChefID     = ThemeHelper.makeField();
    private final JTextField txtKitchenID  = ThemeHelper.makeField();
    private final JTextField txtDateTime   = ThemeHelper.makeField();
    private final JTextField txtUpdateID   = ThemeHelper.makeField();
    private final JTextField txtNewTech    = ThemeHelper.makeField();
    private final JTextField txtDeleteID   = ThemeHelper.makeField();
    private final JTextArea  outputArea    = ThemeHelper.makeOutputArea();

    public WorkshopPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(ThemeHelper.BG_MAIN);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(ThemeHelper.makeTitle("📋  Workshop Management"), BorderLayout.NORTH);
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
        JPanel p = titledPanel("Add New Workshop");
        GridBagConstraints gc = defaultGC();
        addRow(p, gc, 0, "Title:",                    txtTitle);
        addRow(p, gc, 1, "Technique:",                txtTechnique);
        addRow(p, gc, 2, "Chef ID:",                  txtChefID);
        addRow(p, gc, 3, "Kitchen ID:",               txtKitchenID);
        addRow(p, gc, 4, "Date (yyyy-MM-dd HH:mm):",  txtDateTime);
        JButton btn = ThemeHelper.makeButton("Add Workshop");
        btn.addActionListener(e -> addWorkshop());
        gc.gridx = 0; gc.gridy = 5; gc.gridwidth = 2; gc.insets = new Insets(14, 10, 6, 10);
        p.add(btn, gc);
        return p;
    }

    private JPanel buildRight() {
        JPanel p = titledPanel("Update / Delete");
        GridBagConstraints gc = defaultGC();
        addRow(p, gc, 0, "Workshop ID to Update:", txtUpdateID);
        addRow(p, gc, 1, "New Technique:",          txtNewTech);
        JButton btnU = ThemeHelper.makeButton("Update Technique");
        btnU.addActionListener(e -> updateWorkshop());
        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2; gc.insets = new Insets(10, 10, 16, 10);
        p.add(btnU, gc);
        JSeparator sep = new JSeparator(); sep.setForeground(ThemeHelper.BORDER_COLOR);
        gc.gridy = 3; gc.insets = new Insets(0, 10, 10, 10); p.add(sep, gc);
        addRow(p, gc, 4, "Workshop ID to Delete:", txtDeleteID);
        JButton btnD = ThemeHelper.makeButton("Delete Workshop");
        btnD.setBackground(new Color(180, 60, 60));
        btnD.addActionListener(e -> deleteWorkshop());
        gc.gridy = 5; gc.insets = new Insets(10, 10, 6, 10); p.add(btnD, gc);
        return p;
    }

    private JPanel buildOutputSection() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(ThemeHelper.BG_MAIN);
        JButton btnView = ThemeHelper.makeButton("View All Workshops");
        btnView.addActionListener(e -> viewWorkshops());
        p.add(btnView, BorderLayout.NORTH);
        p.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        return p;
    }

    private void addWorkshop() {
        String sql = "INSERT INTO Workshop (Title, Technique, ChefID, KitchenID, ScheduledDateTime) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtTitle.getText());
            ps.setString(2, txtTechnique.getText());
            ps.setInt(3, Integer.parseInt(txtChefID.getText()));
            ps.setInt(4, Integer.parseInt(txtKitchenID.getText()));
            ps.setTimestamp(5, Timestamp.valueOf(txtDateTime.getText() + ":00"));
            ps.executeUpdate();
            outputArea.setText("✅ Workshop added successfully.");
            txtTitle.setText(""); txtTechnique.setText(""); txtChefID.setText("");
            txtKitchenID.setText(""); txtDateTime.setText("");
        } catch (Exception e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void viewWorkshops() {
        StringBuilder sb = new StringBuilder();
        String sql = "SELECT w.WorkshopID, w.Title, w.Technique, c.Name AS ChefName, k.Name AS KitchenName, w.ScheduledDateTime " +
                "FROM Workshop w JOIN Chef c ON w.ChefID = c.ChefID JOIN Kitchen k ON w.KitchenID = k.KitchenID";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                sb.append(String.format("ID: %d | Title: %-20s | Technique: %-20s | Chef: %-15s | Kitchen: %-15s | Date: %s%n",
                        rs.getInt("WorkshopID"), rs.getString("Title"), rs.getString("Technique"),
                        rs.getString("ChefName"), rs.getString("KitchenName"), rs.getTimestamp("ScheduledDateTime")));
            outputArea.setText(sb.length() > 0 ? sb.toString() : "No workshops found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void updateWorkshop() {
        String sql = "UPDATE Workshop SET Technique = ? WHERE WorkshopID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtNewTech.getText());
            ps.setInt(2, Integer.parseInt(txtUpdateID.getText()));
            int rows = ps.executeUpdate();
            outputArea.setText(rows > 0 ? "✅ Workshop updated." : "⚠️ Workshop not found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void deleteWorkshop() {
        String sql = "DELETE FROM Workshop WHERE WorkshopID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtDeleteID.getText()));
            int rows = ps.executeUpdate();
            outputArea.setText(rows > 0 ? "✅ Workshop deleted." : "⚠️ Workshop not found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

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
