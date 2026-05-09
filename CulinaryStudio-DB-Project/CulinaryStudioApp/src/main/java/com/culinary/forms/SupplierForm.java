package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import java.sql.*;
import java.util.Scanner;

public class SupplierForm {

    public static void menu(Scanner sc) {
        while (true) {
            System.out.println("\n--- Supplier Management ---");
            System.out.println("1. Add Supplier");
            System.out.println("2. View All Suppliers");
            System.out.println("3. View Supplier Delivery History");
            System.out.println("4. Update Supplier Contact Info");
            System.out.println("5. Delete Supplier");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            int choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1: addSupplier(sc);              break;
                case 2: viewSuppliers();              break;
                case 3: viewDeliveryHistory(sc);      break;
                case 4: updateSupplierContact(sc);    break;
                case 5: deleteSupplier(sc);           break;
                case 0: return;
            }
        }
    }

    public static void addSupplier(Scanner sc) {
        System.out.print("Enter Supplier Name: ");    String name        = sc.nextLine();
        System.out.print("Enter Contact Info: ");     String contactInfo = sc.nextLine();
        System.out.print("Enter Location: ");         String location    = sc.nextLine();

        String sql = "INSERT INTO Supplier (Name, ContactInfo, Location) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, contactInfo);
            ps.setString(3, location);
            ps.executeUpdate();
            System.out.println("Supplier added successfully.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void viewSuppliers() {
        String sql = "SELECT * FROM Supplier";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- All Suppliers ---");
            while (rs.next()) {
                System.out.printf("ID: %d │ Name: %s │ Contact: %s │ Location: %s%n",
                        rs.getInt("SupplierID"),
                        rs.getString("Name"),
                        rs.getString("ContactInfo"),
                        rs.getString("Location"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void viewDeliveryHistory(Scanner sc) {
        System.out.print("Enter Supplier ID: "); int supplierId = Integer.parseInt(sc.nextLine());
        String sql =
                "SELECT s.Name AS SupplierName, id.DeliveryID, id.DeliveryDate, " +
                        "       i.Name AS Ingredient, ib.Quantity, ib.ExpirationDate " +
                        "FROM Supplier s " +
                        "JOIN IngredientDelivery id ON s.SupplierID = id.SupplierID " +
                        "JOIN IngredientBatch ib ON id.DeliveryID = ib.DeliveryID " +
                        "JOIN Ingredient i ON ib.IngredientID = i.IngredientID " +
                        "WHERE s.SupplierID = ? " +
                        "ORDER BY id.DeliveryDate DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, supplierId);
            ResultSet rs = ps.executeQuery();
            System.out.println("\n--- Delivery History for Supplier " + supplierId + " ---");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("DeliveryID: %d │ Date: %s │ Ingredient: %s │ Qty: %.2f │ Expires: %s%n",
                        rs.getInt("DeliveryID"),
                        rs.getDate("DeliveryDate"),
                        rs.getString("Ingredient"),
                        rs.getDouble("Quantity"),
                        rs.getDate("ExpirationDate"));
            }
            if (!found) System.out.println("No delivery history found for this supplier.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void updateSupplierContact(Scanner sc) {
        System.out.print("Enter Supplier ID to update: "); int id = Integer.parseInt(sc.nextLine());
        System.out.print("New Contact Info: ");            String contactInfo = sc.nextLine();

        String sql = "UPDATE Supplier SET ContactInfo = ? WHERE SupplierID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, contactInfo);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Contact info updated." : "Supplier not found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void deleteSupplier(Scanner sc) {
        System.out.print("Enter Supplier ID to delete: "); int id = Integer.parseInt(sc.nextLine());

        String sql = "DELETE FROM Supplier WHERE SupplierID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Supplier deleted." : "Supplier not found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
