package org.example;

import com.culinary.forms.*;
import com.culinary.UI.ThemeHelper;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Main extends JFrame {

    private final JPanel contentPanel = new JPanel(new BorderLayout());

    public Main() {
        setTitle("Culinary Studio DB System");
        setSize(1000, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ── Sidebar ────────────────────────────────────────────
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(ThemeHelper.BG_DARK);
        sidebar.setPreferredSize(new Dimension(210, 0));

        // Logo / App name
        JLabel logo = new JLabel("🍽  Culinary Studio", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        logo.setForeground(ThemeHelper.ACCENT);
        logo.setBorder(new EmptyBorder(24, 12, 20, 12));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(logo);

        JSeparator sep = new JSeparator();
        sep.setForeground(ThemeHelper.ACCENT_DARK);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sidebar.add(sep);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        // Nav buttons
        String[] labels = {
                "👨‍🍳  Chefs",
                "🏠  Kitchens",
                "📋  Workshops",
                "🎓  Students",
                "📝  Enrollments",
                "🚚  Suppliers",
                "🌿  Ingredients",
                "📦  Deliveries & Batches",
                "⚖️  Batch Usage",
                "📊  Reports"
        };

        for (int i = 0; i < labels.length; i++) {
            final int index = i + 1;
            JButton btn = ThemeHelper.makeSidebarButton(labels[i]);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.addActionListener(e -> showPanel(index));
            sidebar.add(btn);
        }

        sidebar.add(Box.createVerticalGlue());

        // Exit button at the bottom
        JButton btnExit = ThemeHelper.makeSidebarButton("🚪  Exit");
        btnExit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btnExit.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnExit.addActionListener(e -> System.exit(0));
        sidebar.add(btnExit);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));

        // ── Content area ───────────────────────────────────────
        contentPanel.setBackground(ThemeHelper.BG_MAIN);
        showWelcome();

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    private void showPanel(int choice) {
        contentPanel.removeAll();
        switch (choice) {
            case 1:  contentPanel.add(new ChefPanel());         break;
            case 2:  contentPanel.add(new KitchenPanel());      break;
            case 3:  contentPanel.add(new WorkshopPanel());     break;
            case 4:  contentPanel.add(new StudentPanel());      break;
            case 5:  contentPanel.add(new EnrollmentPanel());   break;
            case 6:  contentPanel.add(new SupplierPanel());     break;
            case 7:  contentPanel.add(new IngredientPanel());   break;
            case 8:  contentPanel.add(new DeliveryPanel());     break;
            case 9:  contentPanel.add(new BatchUsagePanel());   break;
            case 10: contentPanel.add(new ReportsPanel());      break;
        }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showWelcome() {
        JPanel welcome = new JPanel(new GridBagLayout());
        welcome.setBackground(ThemeHelper.BG_MAIN);

        JLabel title = new JLabel("Welcome to Culinary Studio");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(ThemeHelper.ACCENT);

        JLabel sub = new JLabel("Select a section from the sidebar to get started.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        sub.setForeground(ThemeHelper.TEXT_DARK);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0; gc.insets = new Insets(0, 0, 12, 0);
        welcome.add(title, gc);
        gc.gridy = 1;
        welcome.add(sub, gc);

        contentPanel.add(welcome);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}
