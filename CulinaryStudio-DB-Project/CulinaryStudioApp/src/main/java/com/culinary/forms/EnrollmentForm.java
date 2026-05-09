package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import java.sql.*;
import java.util.Scanner;

public class EnrollmentForm {

    public static void menu(Scanner sc) {
        while (true) {
            System.out.println("\n--- Enrollment Management ---");
            System.out.println("1. Enroll Student");
            System.out.println("2. View All Enrollments");
            System.out.println("3. View Enrollments by Workshop");
            System.out.println("4. Update Payment Status");
            System.out.println("5. Delete Enrollment");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            int choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1: addEnrollment(sc);           break;
                case 2: viewEnrollments();           break;
                case 3: viewByWorkshop(sc);          break;
                case 4: updatePaymentStatus(sc);     break;
                case 5: deleteEnrollment(sc);        break;
                case 0: return;
            }
        }
    }

    public static void addEnrollment(Scanner sc) {
        System.out.print("Enter Student ID: ");    int studentId  = Integer.parseInt(sc.nextLine());
        System.out.print("Enter Workshop ID: ");   int workshopId = Integer.parseInt(sc.nextLine());
        System.out.print("Enrollment Date (YYYY-MM-DD): "); String date = sc.nextLine();
        System.out.print("Payment Status (Paid/Pending/Cancelled): "); String status = sc.nextLine();

        String sql = "INSERT INTO Enrollment (StudentID, WorkshopID, EnrollmentDate, PaymentStatus) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, workshopId);
            ps.setDate(3, Date.valueOf(date));
            ps.setString(4, status);
            ps.executeUpdate();
            System.out.println("Enrollment added successfully.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void viewEnrollments() {
        String sql = "SELECT * FROM Enrollment";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- All Enrollments ---");
            while (rs.next()) {
                System.out.printf("ID: %d │ StudentID: %d │ WorkshopID: %d │ Date: %s │ Status: %s%n",
                        rs.getInt("EnrollmentID"),
                        rs.getInt("StudentID"),
                        rs.getInt("WorkshopID"),
                        rs.getDate("EnrollmentDate"),
                        rs.getString("PaymentStatus"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void viewByWorkshop(Scanner sc) {
        System.out.print("Enter Workshop ID: "); int workshopId = Integer.parseInt(sc.nextLine());
        String sql =
                "SELECT e.EnrollmentID, s.Name AS StudentName, s.Email, " +
                        "       e.EnrollmentDate, e.PaymentStatus " +
                        "FROM Enrollment e " +
                        "JOIN Student s ON e.StudentID = s.StudentID " +
                        "WHERE e.WorkshopID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, workshopId);
            ResultSet rs = ps.executeQuery();
            System.out.println("\n--- Enrollments for Workshop " + workshopId + " ---");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("EnrollmentID: %d │ Student: %s │ Email: %s │ Date: %s │ Status: %s%n",
                        rs.getInt("EnrollmentID"),
                        rs.getString("StudentName"),
                        rs.getString("Email"),
                        rs.getDate("EnrollmentDate"),
                        rs.getString("PaymentStatus"));
            }
            if (!found) System.out.println("No enrollments found for this workshop.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void updatePaymentStatus(Scanner sc) {
        System.out.print("Enter Enrollment ID to update: "); int id = Integer.parseInt(sc.nextLine());
        System.out.print("New Payment Status (Paid/Pending/Cancelled): "); String status = sc.nextLine();

        String sql = "UPDATE Enrollment SET PaymentStatus = ? WHERE EnrollmentID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Payment status updated." : "Enrollment not found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void deleteEnrollment(Scanner sc) {
        System.out.print("Enter Enrollment ID to delete: "); int id = Integer.parseInt(sc.nextLine());

        String sql = "DELETE FROM Enrollment WHERE EnrollmentID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Enrollment deleted." : "Enrollment not found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
