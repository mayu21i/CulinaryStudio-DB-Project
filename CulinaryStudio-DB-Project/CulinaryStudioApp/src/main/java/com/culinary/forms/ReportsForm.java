package com.culinary.forms;

import com.culinary.db.DatabaseHelper;

import javax.swing.plaf.nimbus.State;
import java.sql.*;
import java.util.Scanner;


public class ReportsForm {
    public static void reportsMenu(Scanner sc) {
        while (true) {
            System.out.println("\n=== Reports ===");
            System.out.println("1. Most Popular Workshop Specialty");
            System.out.println("2. Unused Kitchens Last Month");
            System.out.println("3. Top Supplier by Quantity Last Month");
            System.out.println("4. Inactive Chefs Last Month");
            System.out.println("5. Ingredient Batches per Kitchen Last Month");
            System.out.println("6. Student Contact Info & Workshop Count");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            int choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1: MostPopularSpecialty(); break;
                case 2: UnusedKitchens(); break;
                case 3: TopSupplier(); break;
                case 4: InactiveChefs(); break;
                case 5: BatchesPerKitchen(); break;
                case 6: StudentWorkshopCount(); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    public static void MostPopularSpecialty() {
        String sql = "SELECT TOP 1 c.Specialty, COUNT(e.EnrollmentID) AS TotalEnrollments " +
                "FROM Chef c " +
                "JOIN Workshop w ON c.ChefID = w.ChefID " +
                "JOIN Enrollment e ON w.WorkshopID = e.WorkshopID " +
                "GROUP BY c.Specialty " +
                "ORDER BY TotalEnrollments DESC";
        try (Connection c = DatabaseHelper.getConnection();
             Statement s = c.createStatement();
            ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()){
                System.out.printf("Most Popular Specialty: %s | Number of Enrollments: %d\n",
                        rs.getString("Specialty"), rs.getInt("TotalEnrollments"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    public static void UnusedKitchens() {
        String sql = "SELECT k.KitchenID, k.Name " +
                "FROM Kitchen k " +
                "WHERE k.KitchenID NOT IN ( " +
                "SELECT DISTINCT w.KitchenID " +
                "FROM Workshop w " +
                "WHERE w.ScheduledDateTime >= DATEADD(MONTH, -1, GETDATE()) " +
                "AND w.ScheduledDateTime < GETDATE()" +
                ")";
        try (Connection c = DatabaseHelper.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()){
                System.out.printf(" %d | %s\n",
                        rs.getInt("KitchenID"), rs.getString("Name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void TopSupplier() {
        String sql = "SELECT TOP 1 s.Name, SUM(ib.Quantity) AS TotalQuantity " +
                "FROM Supplier s " +
                "JOIN IngredientDelivery id ON s.SupplierID = id.SupplierID " +
                "JOIN IngredientBatch ib ON id.DeliveryID = ib.DeliveryID " +
                "WHERE id.DeliveryDate >= DATEADD(MONTH, -1, GETDATE()) " +
                "AND id.DeliveryDate < GETDATE() " +
                "GROUP BY s.Name " +
                "ORDER BY TotalQuantity DESC";
        try (Connection c = DatabaseHelper.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()){
                System.out.printf("Top Supplier: %s | Quantity Supplied: %.2f\n",
                        rs.getString("Name"), rs.getDouble("TotalQuantity"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void InactiveChefs() {
        String sql = "SELECT c.ChefID, c.Name, c.Specialty " +
                "FROM Chef c " +
                "WHERE c.ChefID NOT IN ( " +
                "SELECT DISTINCT w.ChefID " +
                "FROM Workshop w " +
                "WHERE w.ScheduledDateTime >= DATEADD(MONTH, -1, GETDATE()) " +
                "AND w.ScheduledDateTime < GETDATE()" +
                ")";
        try (Connection c = DatabaseHelper.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()){
                System.out.printf(" Chef ID: %d | Chef Name: %s | Chef Specialty: %s\n",
                        rs.getInt("ChefID"), rs.getString("Name"), rs.getString("Specialty"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void BatchesPerKitchen() {
        String sql = "SELECT k.Name AS Kitchen, i.Name AS Ingredient, " +
                "ib.BatchID, bu.QuantityConsumed, bu.Station " +
                "FROM Kitchen k " +
                "JOIN Workshop w ON k.KitchenID = w.KitchenID " +
                "JOIN BatchUsage bu ON w.WorkshopID = bu.WorkshopID " +
                "JOIN IngredientBatch ib ON bu.BatchID = ib.BatchID " +
                "JOIN Ingredient i ON ib.IngredientID = i.IngredientID " +
                "WHERE w.ScheduledDateTime >= DATEADD(MONTH, -1, GETDATE()) " +
                "AND w.ScheduledDateTime < GETDATE() " +
                "ORDER BY k.Name, i.Name";
        try (Connection c = DatabaseHelper.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("Kitchen: %s | Ingredient: %s | Batch ID: %d | Qty Consumed: %.2f | Station: %s%n",
                        rs.getString("Kitchen"), rs.getString("Ingredient"),
                        rs.getInt("BatchID"), rs.getDouble("QuantityConsumed"),
                        rs.getString("Station"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void StudentWorkshopCount() {
        String sql = "SELECT s.StudentID, s.Name, s.Email, s.Phone, " +
                "COUNT(e.EnrollmentID) AS TotalWorkshops " +
                "FROM Student s " +
                "LEFT JOIN Enrollment e ON s.StudentID = e.StudentID " +
                "GROUP BY s.StudentID, s.Name, s.Email, s.Phone " +
                "ORDER BY TotalWorkshops DESC";
        try (Connection c = DatabaseHelper.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("ID: %d | Name: %s | Email: %s | Phone: %s | Workshops: %d%n",
                        rs.getInt("StudentID"), rs.getString("Name"),
                        rs.getString("Email"), rs.getString("Phone"),
                        rs.getInt("TotalWorkshops"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
