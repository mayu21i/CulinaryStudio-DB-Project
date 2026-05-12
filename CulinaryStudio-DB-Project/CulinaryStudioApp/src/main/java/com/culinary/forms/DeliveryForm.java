package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class DeliveryForm extends JFrame {
    private JTextField txtSupplierID = new JTextField();
    private JTextField txtDeliveryDate = new JTextField();
    private JTextField txtIngredientID = new JTextField();
    private JTextField txtQuantity = new JTextField();
    private JTextField txtExpirationDate = new JTextField();

    public DeliveryForm() {
        setTitle("Manage Ingredient Deliveries");
        setSize(450, 400);
        setLayout(new GridLayout(6, 2, 10, 10));

        add(new JLabel("Supplier ID:"));
        add(txtSupplierID);

        add(new JLabel("Delivery Date (YYYY-MM-DD):"));
        add(txtDeliveryDate);

        add(new JLabel("Ingredient ID:"));
        add(txtIngredientID);

        add(new JLabel("Quantity:"));
        add(txtQuantity);

        add(new JLabel("Expiration Date (YYYY-MM-DD):"));
        add(txtExpirationDate);

        JButton btnInsert = new JButton("Add Delivery");
        btnInsert.addActionListener(e -> {

            String sql = "INSERT INTO IngredientDelivery (SupplierID, DeliveryDate) VALUES (?, ?)";
            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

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
                        ps2.setDate(4, Date.valueOf(txtExpirationDate.getText()));
                        ps2.executeUpdate();
                    }
                }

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