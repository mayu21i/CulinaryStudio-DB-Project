package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import java.sql.*;
import java.util.Scanner;

public class KitchenForm {

    public static void menu(Scanner sc) {
        while (true) {
            System.out.println("\n=== Kitchen Management ===");
            System.out.println("1. Add Kitchen");
            System.out.println("2. View All Kitchens");
            System.out.println("3. Update Kitchen Capacity");
            System.out.println("4. Delete Kitchen");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choice: ");
            int choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1: addKitchen(sc);            break;
                case 2: viewKitchens();            break;
                case 3: updateKitchenCapacity(sc); break;
                case 4: deleteKitchen(sc);         break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    public static void addKitchen(Scanner sc) {
        System.out.print("Enter Name: ");                       String name     = sc.nextLine();
        System.out.print("Enter Type (e.g. Pastry, Savory): "); String type     = sc.nextLine();
        System.out.print("Enter Capacity: ");                   int capacity    = Integer.parseInt(sc.nextLine());

        String sql = "INSERT INTO Kitchen (Name, Type, Capacity) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, type);
            ps.setInt(3, capacity);
            ps.executeUpdate();
            System.out.println("Kitchen added successfully.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void viewKitchens() {
        String sql = "SELECT * FROM Kitchen";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- Kitchens ---");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("ID: %d | Name: %-20s | Type: %-15s | Capacity: %d%n",
                        rs.getInt("KitchenID"),
                        rs.getString("Name"),
                        rs.getString("Type"),
                        rs.getInt("Capacity"));
            }
            if (!found) System.out.println("No kitchens found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void updateKitchenCapacity(Scanner sc) {
        System.out.print("Enter Kitchen ID to update: "); int id       = Integer.parseInt(sc.nextLine());
        System.out.print("New Capacity: ");               int capacity = Integer.parseInt(sc.nextLine());

        String sql = "UPDATE Kitchen SET Capacity = ? WHERE KitchenID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, capacity);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Kitchen updated successfully." : "Kitchen not found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void deleteKitchen(Scanner sc) {
        System.out.print("Enter Kitchen ID to delete: "); int id = Integer.parseInt(sc.nextLine());

        String sql = "DELETE FROM Kitchen WHERE KitchenID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Kitchen deleted successfully." : "Kitchen not found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }
}