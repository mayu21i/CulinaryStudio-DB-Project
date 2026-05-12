package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import com.culinary.UI.ThemeHelper;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class EnrollmentPanel extends JPanel {

    private final JTextField txtStudentID  = ThemeHelper.makeField();
    private final JTextField txtWorkshopID = ThemeHelper.makeField();
    private final JTextField txtDate       = ThemeHelper.makeField();
    private final JTextField txtStatus     = ThemeHelper.makeField();
    private final JTextField txtUpdateID   = ThemeHelper.makeField();
    private final JTextField txtNewStatus  = ThemeHelper.makeField();
    private final JTextField txtDeleteID   = ThemeHelper.makeField();
    private final JTextArea  outputArea    = ThemeHelper.makeOutputArea();

    public EnrollmentPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(ThemeHelper.BG_MAIN);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(ThemeHelper.makeTitle("📝  Enrollment Management"), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildOutputSection(), BorderLayout.SOUTH);
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 0));
        panel.setBackground(ThemeHelper.BG_MAIN);

        // Left - Add
        JPanel left = titledPanel("Enroll Student");
        GridBagConstraints gc = defaultGC();
        addRow(left, gc, 0, "Student ID:",                      txtStudentID);
        addRow(left, gc, 1, "Workshop ID:",                     txtWorkshopID);
        addRow(left, gc, 2, "Enrollment Date (YYYY-MM-DD):",    txtDate);
        addRow(left, gc, 3, "Payment Status (Paid/Pending):",   txtStatus);
        JButton btnAdd = ThemeHelper.makeButton("Enroll");
        btnAdd.addActionListener(e -> addEnrollment());
        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2; gc.insets = new Insets(14, 10, 6, 10);
        left.add(btnAdd, gc);

        // Right - Update/Delete
        JPanel right = titledPanel("Update / Delete");
        gc = defaultGC();
        addRow(right, gc, 0, "Enrollment ID to Update:", txtUpdateID);
        addRow(right, gc, 1, "New Payment Status:",      txtNewStatus);
        JButton btnU = ThemeHelper.makeButton("Update Status");
        btnU.addActionListener(e -> updateEnrollment());
        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2; gc.insets = new Insets(10, 10, 16, 10);
        right.add(btnU, gc);
        JSeparator sep = new JSeparator(); sep.setForeground(ThemeHelper.BORDER_COLOR);
        gc.gridy = 3; gc.insets = new Insets(0, 10, 10, 10); right.add(sep, gc);
        addRow(right, gc, 4, "Enrollment ID to Delete:", txtDeleteID);
        JButton btnD = ThemeHelper.makeButton("Delete Enrollment");
        btnD.setBackground(new Color(180, 60, 60));
        btnD.addActionListener(e -> deleteEnrollment());
        gc.gridy = 5; gc.insets = new Insets(10, 10, 6, 10); right.add(btnD, gc);

        panel.add(left); panel.add(right);
        return panel;
    }

    private JPanel buildOutputSection() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(ThemeHelper.BG_MAIN);
        JButton btnView = ThemeHelper.makeButton("View All Enrollments");
        btnView.addActionListener(e -> viewEnrollments());
        p.add(btnView, BorderLayout.NORTH);
        p.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        return p;
    }

    private void addEnrollment() {
        String sql = "INSERT INTO Enrollment (StudentID, WorkshopID, EnrollmentDate, PaymentStatus) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtStudentID.getText()));
            ps.setInt(2, Integer.parseInt(txtWorkshopID.getText()));
            ps.setDate(3, Date.valueOf(txtDate.getText()));
            ps.setString(4, txtStatus.getText());
            ps.executeUpdate();
            outputArea.setText("✅ Enrollment added successfully.");
            txtStudentID.setText(""); txtWorkshopID.setText(""); txtDate.setText(""); txtStatus.setText("");
        } catch (Exception e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void viewEnrollments() {
        StringBuilder sb = new StringBuilder();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Enrollment")) {
            while (rs.next())
                sb.append(String.format("ID: %d | StudentID: %d | WorkshopID: %d | Date: %s | Status: %s%n",
                        rs.getInt("EnrollmentID"), rs.getInt("StudentID"), rs.getInt("WorkshopID"),
                        rs.getDate("EnrollmentDate"), rs.getString("PaymentStatus")));
            outputArea.setText(sb.length() > 0 ? sb.toString() : "No enrollments found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void updateEnrollment() {
        String sql = "UPDATE Enrollment SET PaymentStatus = ? WHERE EnrollmentID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtNewStatus.getText()); ps.setInt(2, Integer.parseInt(txtUpdateID.getText()));
            outputArea.setText(ps.executeUpdate() > 0 ? "✅ Status updated." : "⚠️ Enrollment not found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void deleteEnrollment() {
        String sql = "DELETE FROM Enrollment WHERE EnrollmentID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtDeleteID.getText()));
            outputArea.setText(ps.executeUpdate() > 0 ? "✅ Enrollment deleted." : "⚠️ Not found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private JPanel titledPanel(String title) {
        JPanel p = new JPanel(new GridBagLayout()); p.setBackground(ThemeHelper.BG_MAIN);
        p.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(ThemeHelper.BORDER_COLOR),
                title, 0, 0, ThemeHelper.FONT_LABEL, ThemeHelper.ACCENT_DARK)); return p;
    }
    private GridBagConstraints defaultGC() {
        GridBagConstraints gc = new GridBagConstraints(); gc.fill = GridBagConstraints.HORIZONTAL; gc.insets = new Insets(6, 10, 6, 10); return gc;
    }
    private void addRow(JPanel p, GridBagConstraints gc, int row, String label, JTextField field) {
        gc.gridwidth = 1; gc.gridx = 0; gc.gridy = row; gc.weightx = 0.4; p.add(ThemeHelper.makeLabel(label), gc);
        gc.gridx = 1; gc.weightx = 0.6; p.add(field, gc);
    }
}
