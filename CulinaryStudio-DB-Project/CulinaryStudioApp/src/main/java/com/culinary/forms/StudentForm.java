package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import java.sql.*;
import java.util.Scanner;

public class StudentForm {

    private static Scanner sc = new Scanner(System.in);

    public static void menu() {
        while (true) {
            System.out.println("\n=== Student Management ===");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Update Student Email");
            System.out.println("4. Delete Student");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choice: ");
            int choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1: addStudent();         break;
                case 2: viewStudents();       break;
                case 3: updateStudentEmail(); break;
                case 4: deleteStudent();      break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    public static void addStudent() {
        System.out.print("Enter Name: ");  String name  = sc.nextLine();
        System.out.print("Enter Email: "); String email = sc.nextLine();
        System.out.print("Enter Phone: "); String phone = sc.nextLine();

        String sql = "INSERT INTO Student (Name, Email, Phone) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.executeUpdate();
            System.out.println("Student added successfully.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void viewStudents() {
        String sql = "SELECT * FROM Student";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- Students ---");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("ID: %d | Name: %-20s | Email: %-30s | Phone: %s%n",
                        rs.getInt("StudentID"),
                        rs.getString("Name"),
                        rs.getString("Email"),
                        rs.getString("Phone"));
            }
            if (!found) System.out.println("No students found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void updateStudentEmail() {
        System.out.print("Enter Student ID to update: "); int id    = Integer.parseInt(sc.nextLine());
        System.out.print("New Email: ");                   String email = sc.nextLine();

        String sql = "UPDATE Student SET Email = ? WHERE StudentID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Student updated successfully." : "Student not found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void deleteStudent() {
        System.out.print("Enter Student ID to delete: "); int id = Integer.parseInt(sc.nextLine());

        String sql = "DELETE FROM Student WHERE StudentID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Student deleted successfully." : "Student not found.");
        } catch (SQLException e) { e.printStackTrace(); }
    }
}