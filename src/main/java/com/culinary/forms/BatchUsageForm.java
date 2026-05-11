package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class BatchUsageForm extends JFrame {

    private final JTextField txtBatchID = new JTextField();
    private final JTextField txtWorkshopID = new JTextField();
    private final JTextField txtQty = new JTextField();
    private final JTextField txtStation = new JTextField();

    public BatchUsageForm() {
        setTitle("Log & Update Batch Usage");
        setSize(500, 400);
        setLayout(new GridLayout(6, 2, 10, 10));


        add(new JLabel("Batch ID:")); add(txtBatchID);
        add(new JLabel("Workshop ID:")); add(txtWorkshopID);
        add(new JLabel("Quantity Consumed:")); add(txtQty);
        add(new JLabel("Station:")); add(txtStation);


        JButton btnSave = new JButton("Record Usage");
        btnSave.addActionListener(e -> {
            String sql = "INSERT INTO BatchUsage (BatchID, WorkshopID, QuantityConsumed, Station) VALUES (?, ?, ?, ?)";
            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, Integer.parseInt(txtBatchID.getText()));
                ps.setInt(2, Integer.parseInt(txtWorkshopID.getText()));
                ps.setDouble(3, Double.parseDouble(txtQty.getText()));
                ps.setString(4, txtStation.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Usage Recorded Successfully!");
            } catch (SQLException ex) { ex.printStackTrace(); }
        });
        add(btnSave);

        JButton btnUpdate = new JButton("Update Qty (By BatchID)");
        btnUpdate.addActionListener(e -> {
            String sql = "UPDATE BatchUsage SET QuantityConsumed = ? WHERE BatchID = ?";
            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, Double.parseDouble(txtQty.getText()));
                ps.setInt(2, Integer.parseInt(txtBatchID.getText()));
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Quantity Updated!");
                } else {
                    JOptionPane.showMessageDialog(this, "Batch ID not found.");
                }
            } catch (SQLException ex) { ex.printStackTrace(); }
        });
        add(btnUpdate);

        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }
}