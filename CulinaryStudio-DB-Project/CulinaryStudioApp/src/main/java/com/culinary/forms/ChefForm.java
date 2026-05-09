package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import java.sql.*;
import java.util.Scanner;

public class ChefForm {

    private static Scanner sc = new Scanner(System.in);

    public static void menu() {
        while (true) {
            System.out.println("\n=== Chef Management ===");
            System.out.println("1. Add Chef");
            System.out.println("2. View All Chefs");
            System.out.println("3. Update Chef Specialty");
            System.out.println("4. Delete Chef");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choice: ");
            int choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1: addChef();             break;
                case 2: viewChefs();           break;
                case 3: updateChefSpecialty(); break;
                case 4: deleteChef();          break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    public static void addChef() {
        System.out.print("Enter Name: ");      String name = sc.nextLine();
        System.out.print("Enter Specialty: "); String spec = sc.nextLine();
        System.out.print("Enter Bio: ");       String bio  = sc.nextLine();

        String sql = "INSERT INTO Chef (Name, Specialty, Bio) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, spec);
            ps.setString(3, bio);
            ps.executeUpdate();
            System.out.println("Chef added successfully.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void viewChefs() {
        String sql = "SELECT * FROM Chef";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- Chefs ---");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("ID: %d | Name: %-20s | Specialty: %-25s | Bio: %s%n",
                        rs.getInt("ChefID"),
                        rs.getString("Name"),
                        rs.getString("Specialty"),
                        rs.getString("Bio"));
            }
            if (!found) System.out.println("No chefs found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void updateChefSpecialty() {
        System.out.print("Enter Chef ID to update: "); int id   = Integer.parseInt(sc.nextLine());
        System.out.print("New Specialty: ");            String spec = sc.nextLine();

        String sql = "UPDATE Chef SET Specialty = ? WHERE ChefID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, spec);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Chef updated successfully." : "Chef not found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void deleteChef() {
        System.out.print("Enter Chef ID to delete: "); int id = Integer.parseInt(sc.nextLine());

        String sql = "DELETE FROM Chef WHERE ChefID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Chef deleted successfully." : "Chef not found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

}