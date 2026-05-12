package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import com.culinary.UI.ThemeHelper;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class ReportsPanel extends JPanel {

    private final JTextArea outputArea = ThemeHelper.makeOutputArea();

    public ReportsPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(ThemeHelper.BG_MAIN);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(ThemeHelper.makeTitle("📊  Reports"), BorderLayout.NORTH);
        add(buildButtons(), BorderLayout.CENTER);
        add(new JScrollPane(outputArea), BorderLayout.SOUTH);
    }

    private JPanel buildButtons() {
        JPanel p = new JPanel(new GridLayout(3, 2, 14, 14));
        p.setBackground(ThemeHelper.BG_MAIN);

        String[] labels = {
                "1. Most Popular Specialty",
                "2. Unused Kitchens Last Month",
                "3. Top Supplier by Quantity",
                "4. Inactive Chefs Last Month",
                "5. Ingredient Batches per Kitchen",
                "6. Student Workshop Count"
        };

        for (int i = 0; i < labels.length; i++) {
            final int idx = i + 1;
            JButton btn = ThemeHelper.makeButton(labels[i]);
            btn.addActionListener(e -> runReport(idx));
            p.add(btn);
        }
        return p;
    }

    private void runReport(int choice) {
        String sql;
        switch (choice) {
            case 1:
                sql = "SELECT TOP 1 c.Specialty, COUNT(e.EnrollmentID) AS TotalEnrollments " +
                        "FROM Chef c JOIN Workshop w ON c.ChefID = w.ChefID " +
                        "JOIN Enrollment e ON w.WorkshopID = e.WorkshopID " +
                        "GROUP BY c.Specialty ORDER BY TotalEnrollments DESC";
                runAndDisplay(sql, "Most Popular Specialty",
                        rs -> String.format("Specialty: %s | Enrollments: %d%n",
                                rs.getString("Specialty"), rs.getInt("TotalEnrollments")));
                break;
            case 2:
                sql = "SELECT k.KitchenID, k.Name FROM Kitchen k " +
                        "WHERE k.KitchenID NOT IN (SELECT DISTINCT w.KitchenID FROM Workshop w " +
                        "WHERE w.ScheduledDateTime >= DATEADD(MONTH,-1,GETDATE()) AND w.ScheduledDateTime < GETDATE())";
                runAndDisplay(sql, "Unused Kitchens Last Month",
                        rs -> String.format("ID: %d | Kitchen: %s%n", rs.getInt("KitchenID"), rs.getString("Name")));
                break;
            case 3:
                sql = "SELECT TOP 1 s.Name, SUM(ib.Quantity) AS TotalQuantity " +
                        "FROM Supplier s JOIN IngredientDelivery id ON s.SupplierID = id.SupplierID " +
                        "JOIN IngredientBatch ib ON id.DeliveryID = ib.DeliveryID " +
                        "WHERE id.DeliveryDate >= DATEADD(MONTH,-1,GETDATE()) AND id.DeliveryDate < GETDATE() " +
                        "GROUP BY s.Name ORDER BY TotalQuantity DESC";
                runAndDisplay(sql, "Top Supplier Last Month",
                        rs -> String.format("Supplier: %s | Total Qty: %.2f%n",
                                rs.getString("Name"), rs.getDouble("TotalQuantity")));
                break;
            case 4:
                sql = "SELECT c.ChefID, c.Name, c.Specialty FROM Chef c " +
                        "WHERE c.ChefID NOT IN (SELECT DISTINCT w.ChefID FROM Workshop w " +
                        "WHERE w.ScheduledDateTime >= DATEADD(MONTH,-1,GETDATE()) AND w.ScheduledDateTime < GETDATE())";
                runAndDisplay(sql, "Inactive Chefs Last Month",
                        rs -> String.format("ID: %d | Name: %-20s | Specialty: %s%n",
                                rs.getInt("ChefID"), rs.getString("Name"), rs.getString("Specialty")));
                break;
            case 5:
                sql = "SELECT k.Name AS Kitchen, i.Name AS Ingredient, ib.BatchID, bu.QuantityConsumed, bu.Station " +
                        "FROM Kitchen k JOIN Workshop w ON k.KitchenID = w.KitchenID " +
                        "JOIN BatchUsage bu ON w.WorkshopID = bu.WorkshopID " +
                        "JOIN IngredientBatch ib ON bu.BatchID = ib.BatchID " +
                        "JOIN Ingredient i ON ib.IngredientID = i.IngredientID " +
                        "WHERE w.ScheduledDateTime >= DATEADD(MONTH,-1,GETDATE()) AND w.ScheduledDateTime < GETDATE() " +
                        "ORDER BY k.Name, i.Name";
                runAndDisplay(sql, "Ingredient Batches per Kitchen",
                        rs -> String.format("Kitchen: %-15s | Ingredient: %-15s | BatchID: %d | Qty: %.2f | Station: %s%n",
                                rs.getString("Kitchen"), rs.getString("Ingredient"),
                                rs.getInt("BatchID"), rs.getDouble("QuantityConsumed"), rs.getString("Station")));
                break;
            case 6:
                sql = "SELECT s.StudentID, s.Name, s.Email, s.Phone, COUNT(e.EnrollmentID) AS TotalWorkshops " +
                        "FROM Student s LEFT JOIN Enrollment e ON s.StudentID = e.StudentID " +
                        "GROUP BY s.StudentID, s.Name, s.Email, s.Phone ORDER BY TotalWorkshops DESC";
                runAndDisplay(sql, "Student Workshop Count",
                        rs -> String.format("ID: %d | Name: %-20s | Email: %-25s | Phone: %-15s | Workshops: %d%n",
                                rs.getInt("StudentID"), rs.getString("Name"), rs.getString("Email"),
                                rs.getString("Phone"), rs.getInt("TotalWorkshops")));
                break;
        }
    }

    @FunctionalInterface
    interface RowFormatter { String format(ResultSet rs) throws SQLException; }

    private void runAndDisplay(String sql, String title, RowFormatter formatter) {
        StringBuilder sb = new StringBuilder("=== ").append(title).append(" ===\n");
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            boolean found = false;
            while (rs.next()) { found = true; sb.append(formatter.format(rs)); }
            if (!found) sb.append("No results found.\n");
        } catch (SQLException e) { sb.append("❌ Error: ").append(e.getMessage()); }
        outputArea.setText(sb.toString());
    }
}
