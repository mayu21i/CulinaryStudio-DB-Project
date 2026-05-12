package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class IngredientForm extends JFrame {
    private final JTextField txtName = new JTextField();
    private final JTextField txtUnit = new JTextField();
    private final JTextField txtDeleteID = new JTextField();

    public IngredientForm() {
        setTitle("Manage Ingredients");
        setSize(450, 350);
        setLayout(new GridLayout(6, 2, 10, 10));

        add(new JLabel("Ingredient Name:"));
        add(txtName);

        add(new JLabel("Unit (e.g., kg, g):"));
        add(txtUnit);

        JButton btnAdd = new JButton("Add Ingredient");
        btnAdd.addActionListener(e -> {
            String sql = "INSERT INTO Ingredient (Name, UnitOfMeasurement) VALUES (?, ?)";
            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, txtName.getText());
                ps.setString(2, txtUnit.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Ingredient Added Successfully!");
                txtName.setText("");
                txtUnit.setText("");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });
        add(btnAdd);
        add(new JLabel(""));

        add(new JLabel("Enter ID to Delete:"));
        add(txtDeleteID);

        JButton btnDelete = new JButton("Delete Ingredient");
        btnDelete.addActionListener(e -> {
            String sql = "DELETE FROM Ingredient WHERE IngredientID = ?";
            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, Integer.parseInt(txtDeleteID.getText()));
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Ingredient Deleted!");
                    txtDeleteID.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Ingredient ID not found.");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });
        add(btnDelete);

        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }
}