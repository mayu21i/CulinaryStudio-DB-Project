package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import com.culinary.UI.ThemeHelper;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class BatchUsagePanel extends JPanel {

    private final JTextField txtBatchID    = ThemeHelper.makeField();
    private final JTextField txtWorkshopID = ThemeHelper.makeField();
    private final JTextField txtQty        = ThemeHelper.makeField();
    private final JTextField txtStation    = ThemeHelper.makeField();
    private final JTextField txtUpdateBatch= ThemeHelper.makeField();
    private final JTextField txtNewQty     = ThemeHelper.makeField();
    private final JTextArea  outputArea    = ThemeHelper.makeOutputArea();

    public BatchUsagePanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(ThemeHelper.BG_MAIN);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(ThemeHelper.makeTitle("⚖️  Batch Usage"), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildOutputSection(), BorderLayout.SOUTH);
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 0));
        panel.setBackground(ThemeHelper.BG_MAIN);

        JPanel left = titledPanel("Record Usage");
        GridBagConstraints gc = defaultGC();
        addRow(left, gc, 0, "Batch ID:",           txtBatchID);
        addRow(left, gc, 1, "Workshop ID:",         txtWorkshopID);
        addRow(left, gc, 2, "Quantity Consumed:",   txtQty);
        addRow(left, gc, 3, "Station:",             txtStation);
        JButton btnAdd = ThemeHelper.makeButton("Record Usage");
        btnAdd.addActionListener(e -> recordUsage());
        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2; gc.insets = new Insets(14, 10, 6, 10);
        left.add(btnAdd, gc);

        JPanel right = titledPanel("Update Quantity");
        gc = defaultGC();
        addRow(right, gc, 0, "Batch ID to Update:", txtUpdateBatch);
        addRow(right, gc, 1, "New Quantity:",        txtNewQty);
        JButton btnU = ThemeHelper.makeButton("Update Quantity");
        btnU.addActionListener(e -> updateUsage());
        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2; gc.insets = new Insets(14, 10, 6, 10);
        right.add(btnU, gc);

        panel.add(left); panel.add(right);
        return panel;
    }

    private JPanel buildOutputSection() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(ThemeHelper.BG_MAIN);
        JButton btnView = ThemeHelper.makeButton("View All Batch Usage");
        btnView.addActionListener(e -> viewUsage());
        p.add(btnView, BorderLayout.NORTH);
        p.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        return p;
    }

    private void recordUsage() {
        String sql = "INSERT INTO BatchUsage (BatchID, WorkshopID, QuantityConsumed, Station) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtBatchID.getText()));
            ps.setInt(2, Integer.parseInt(txtWorkshopID.getText()));
            ps.setDouble(3, Double.parseDouble(txtQty.getText()));
            ps.setString(4, txtStation.getText());
            ps.executeUpdate();
            outputArea.setText("✅ Usage recorded successfully.");
            txtBatchID.setText(""); txtWorkshopID.setText(""); txtQty.setText(""); txtStation.setText("");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void viewUsage() {
        StringBuilder sb = new StringBuilder();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM BatchUsage")) {
            while (rs.next())
                sb.append(String.format("ID: %d | BatchID: %d | WorkshopID: %d | Qty: %.2f | Station: %s%n",
                        rs.getInt("UsageID"), rs.getInt("BatchID"), rs.getInt("WorkshopID"),
                        rs.getDouble("QuantityConsumed"), rs.getString("Station")));
            outputArea.setText(sb.length() > 0 ? sb.toString() : "No usage records found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void updateUsage() {
        String sql = "UPDATE BatchUsage SET QuantityConsumed = ? WHERE BatchID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, Double.parseDouble(txtNewQty.getText()));
            ps.setInt(2, Integer.parseInt(txtUpdateBatch.getText()));
            outputArea.setText(ps.executeUpdate() > 0 ? "✅ Quantity updated." : "⚠️ Batch ID not found.");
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
