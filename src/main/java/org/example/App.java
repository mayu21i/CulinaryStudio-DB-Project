package org.example;

import com.culinary.forms.*;
import javax.swing.*;
import java.awt.*;

public class App {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Culinary Studio - Mustafa's Task");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 300);
            frame.setLayout(new GridLayout(4, 1, 10, 10));
            frame.setLocationRelativeTo(null);

            JLabel label = new JLabel("Choose a form to manage:", SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 16));

            JButton btnIngredients = new JButton("Manage Ingredients");
            JButton btnDeliveries = new JButton("Manage Deliveries");
            JButton btnBatchUsage = new JButton("Log Batch Usage");

            
            btnIngredients.addActionListener(e -> new IngredientForm().setVisible(true));
            btnDeliveries.addActionListener(e -> new DeliveryForm().setVisible(true));
            btnBatchUsage.addActionListener(e -> new BatchUsageForm().setVisible(true));

            frame.add(label);
            frame.add(btnIngredients);
            frame.add(btnDeliveries);
            frame.add(btnBatchUsage);

            frame.setVisible(true);
        });
    }
}