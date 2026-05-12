package com.culinary.forms;

import com.culinary.db.DatabaseHelper;
import com.culinary.UI.ThemeHelper;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class StudentPanel extends JPanel {

    private final JTextField txtName     = ThemeHelper.makeField();
    private final JTextField txtEmail    = ThemeHelper.makeField();
    private final JTextField txtPhone    = ThemeHelper.makeField();
    private final JTextField txtUpdateID = ThemeHelper.makeField();
    private final JTextField txtNewEmail = ThemeHelper.makeField();
    private final JTextField txtDeleteID = ThemeHelper.makeField();
    private final JTextArea  outputArea  = ThemeHelper.makeOutputArea();

    public StudentPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(ThemeHelper.BG_MAIN);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(ThemeHelper.makeTitle("🎓  Student Management"), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildOutputSection(), BorderLayout.SOUTH);
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 0));
        panel.setBackground(ThemeHelper.BG_MAIN);

        // Left - Add
        JPanel left = titledPanel("Add New Student");
        GridBagConstraints gc = defaultGC();
        addRow(left, gc, 0, "Name:",  txtName);
        addRow(left, gc, 1, "Email:", txtEmail);
        addRow(left, gc, 2, "Phone:", txtPhone);
        JButton btnAdd = ThemeHelper.makeButton("Add Student");
        btnAdd.addActionListener(e -> addStudent());
        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2; gc.insets = new Insets(14, 10, 6, 10);
        left.add(btnAdd, gc);

        // Right - Update/Delete
        JPanel right = titledPanel("Update / Delete");
        gc = defaultGC();
        addRow(right, gc, 0, "Student ID to Update:", txtUpdateID);
        addRow(right, gc, 1, "New Email:",             txtNewEmail);
        JButton btnU = ThemeHelper.makeButton("Update Email");
        btnU.addActionListener(e -> updateStudent());
        gc.gridx = 0; gc.gridy = 2; gc.gridwidth = 2; gc.insets = new Insets(10, 10, 16, 10);
        right.add(btnU, gc);
        JSeparator sep = new JSeparator(); sep.setForeground(ThemeHelper.BORDER_COLOR);
        gc.gridy = 3; gc.insets = new Insets(0, 10, 10, 10); right.add(sep, gc);
        addRow(right, gc, 4, "Student ID to Delete:", txtDeleteID);
        JButton btnD = ThemeHelper.makeButton("Delete Student");
        btnD.setBackground(new Color(180, 60, 60));
        btnD.addActionListener(e -> deleteStudent());
        gc.gridy = 5; gc.insets = new Insets(10, 10, 6, 10); right.add(btnD, gc);

        panel.add(left); panel.add(right);
        return panel;
    }

    private JPanel buildOutputSection() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(ThemeHelper.BG_MAIN);
        JButton btnView = ThemeHelper.makeButton("View All Students");
        btnView.addActionListener(e -> viewStudents());
        p.add(btnView, BorderLayout.NORTH);
        p.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        return p;
    }

    private void addStudent() {
        String sql = "INSERT INTO Student (Name, Email, Phone) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtName.getText()); ps.setString(2, txtEmail.getText()); ps.setString(3, txtPhone.getText());
            ps.executeUpdate();
            outputArea.setText("✅ Student added successfully.");
            txtName.setText(""); txtEmail.setText(""); txtPhone.setText("");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void viewStudents() {
        StringBuilder sb = new StringBuilder();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Student")) {
            while (rs.next())
                sb.append(String.format("ID: %d | Name: %-20s | Email: %-30s | Phone: %s%n",
                        rs.getInt("StudentID"), rs.getString("Name"), rs.getString("Email"), rs.getString("Phone")));
            outputArea.setText(sb.length() > 0 ? sb.toString() : "No students found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void updateStudent() {
        String sql = "UPDATE Student SET Email = ? WHERE StudentID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtNewEmail.getText()); ps.setInt(2, Integer.parseInt(txtUpdateID.getText()));
            outputArea.setText(ps.executeUpdate() > 0 ? "✅ Student updated." : "⚠️ Student not found.");
        } catch (SQLException e) { outputArea.setText("❌ Error: " + e.getMessage()); }
    }

    private void deleteStudent() {
        String sql = "DELETE FROM Student WHERE StudentID = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtDeleteID.getText()));
            outputArea.setText(ps.executeUpdate() > 0 ? "✅ Student deleted." : "⚠️ Student not found.");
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
