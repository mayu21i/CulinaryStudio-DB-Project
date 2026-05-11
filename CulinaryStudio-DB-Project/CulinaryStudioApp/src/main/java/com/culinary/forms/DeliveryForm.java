package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class DeliveryForm extends JFrame {
    private JTextField txtSupplierID = new JTextField();
    private JTextField txtDeliveryDate = new JTextField();

    public DeliveryForm() {
        setTitle("Manage Ingredient Deliveries");
        setSize(450, 250);
        setLayout(new GridLayout(3, 2, 10, 10));


        add(new JLabel("Supplier ID:"));
        add(txtSupplierID);

        add(new JLabel("Delivery Date (YYYY-MM-DD):"));
        add(txtDeliveryDate);

        JButton btnInsert = new JButton("Add Delivery");
        btnInsert.addActionListener(e -> {

            String sql = "INSERT INTO IngredientDelivery (SupplierID, DeliveryDate) VALUES (?, ?)";
            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, Integer.parseInt(txtSupplierID.getText()));
                ps.setDate(2, Date.valueOf(txtDeliveryDate.getText()));

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Delivery Record Added Successfully!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        add(btnInsert);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }
}