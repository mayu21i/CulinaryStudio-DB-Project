package com.culinary.forms;
import com.culinary.db.DatabaseHelper;
import java.sql.*;
import java.util.Scanner;
public class WorkshopForm {

    public static void menu(Scanner sc) {
        while (true) {
            System.out.println("\n=== Workshop Management ===");
            System.out.println("1. Add Workshop");
            System.out.println("2. View All Workshops");
            System.out.println("3. Update Workshop Technique");
            System.out.println("4. Delete Workshop");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choice: ");
            int choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1: addWorkshop(sc);             break;
                case 2: viewWorkshops();             break;
                case 3: updateWorkshopTechnique(sc); break;
                case 4: deleteWorkshop(sc);          break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }
    private static boolean chefExists(int chefId) {
        String sql = "SELECT 1 FROM Chef WHERE ChefID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, chefId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    private static boolean kitchenExists(int kitchenId) {
        String sql = "SELECT 1 FROM Kitchen WHERE KitchenID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kitchenId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public static void addWorkshop(Scanner sc) {
        System.out.print("Enter Title: ");
        String title = sc.nextLine();
        System.out.print("Enter Technique: ");
        String technique = sc.nextLine();

        System.out.print("Enter Chef ID: ");
        int chefId = Integer.parseInt(sc.nextLine());
        if (!chefExists(chefId)) {
            System.out.println("Error: Chef ID " + chefId + " does not exist.");
            return;
        }

        System.out.print("Enter Kitchen ID: ");
        int kitchenId = Integer.parseInt(sc.nextLine());
        if (!kitchenExists(kitchenId)) {
            System.out.println("Error: Kitchen ID " + kitchenId + " does not exist.");
            return;
        }

        System.out.print("Enter Scheduled DateTime (yyyy-MM-dd HH:mm): ");
        String dateTimeStr = sc.nextLine();
        Timestamp scheduledDateTime;
        try {
            scheduledDateTime = Timestamp.valueOf(dateTimeStr + ":00");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: Invalid date format. Use yyyy-MM-dd HH:mm");
            return;
        }

        String sql = "INSERT INTO Workshop (Title, Technique, ChefID, KitchenID, ScheduledDateTime) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, technique);
            ps.setInt(3, chefId);
            ps.setInt(4, kitchenId);
            ps.setTimestamp(5, scheduledDateTime);
            ps.executeUpdate();
            System.out.println("Workshop added successfully.");
        } catch (SQLException e) { e.printStackTrace(); }
    }
    public static void viewWorkshops() {
        String sql = "SELECT w.WorkshopID, w.Title, w.Technique, " +
                "c.Name AS ChefName, k.Name AS KitchenName, w.ScheduledDateTime " +
                "FROM Workshop w " +
                "JOIN Chef c ON w.ChefID = c.ChefID " +
                "JOIN Kitchen k ON w.KitchenID = k.KitchenID";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- Workshops ---");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("ID: %d | Title: %-20s | Technique: %-20s | Chef: %-15s | Kitchen: %-15s | Date: %s%n",
                        rs.getInt("WorkshopID"),
                        rs.getString("Title"),
                        rs.getString("Technique"),
                        rs.getString("ChefName"),
                        rs.getString("KitchenName"),
                        rs.getTimestamp("ScheduledDateTime"));
            }
            if (!found) System.out.println("No workshops found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }
    public static void updateWorkshopTechnique(Scanner sc) {
        System.out.print("Enter Workshop ID to update: ");
        int id = Integer.parseInt(sc.nextLine());
        System.out.print("New Technique: ");
        String technique = sc.nextLine();

        String sql = "UPDATE Workshop SET Technique = ? WHERE WorkshopID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, technique);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Workshop updated successfully." : "Workshop not found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }
    public static void deleteWorkshop(Scanner sc) {
        System.out.print("Enter Workshop ID to delete: ");
        int id = Integer.parseInt(sc.nextLine());

        String sql = "DELETE FROM Workshop WHERE WorkshopID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Workshop deleted successfully." : "Workshop not found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }
}




