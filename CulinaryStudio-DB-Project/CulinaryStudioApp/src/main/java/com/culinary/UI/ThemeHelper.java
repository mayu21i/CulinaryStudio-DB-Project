package com.culinary.UI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ThemeHelper {

    // ── Colours ────────────────────────────────────────────────
    public static final Color BG_DARK      = new Color(42,  33,  28);   // dark brown (sidebar)
    public static final Color BG_MAIN      = new Color(252, 247, 240);  // warm cream  (content)
    public static final Color ACCENT       = new Color(193, 139,  75);  // golden
    public static final Color ACCENT_DARK  = new Color(155, 105,  50);  // darker gold (hover)
    public static final Color TEXT_LIGHT   = new Color(255, 245, 230);  // off-white
    public static final Color TEXT_DARK    = new Color(60,  40,  20);   // dark brown text
    public static final Color FIELD_BG     = new Color(255, 252, 245);  // input background
    public static final Color BORDER_COLOR = new Color(210, 180, 140);  // tan border

    // ── Fonts ───────────────────────────────────────────────────
    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_LABEL  = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_FIELD  = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BTN    = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_SIDE   = new Font("Segoe UI", Font.BOLD,  13);

    // ── Reusable factory methods ────────────────────────────────

    /** Gold action button */
    public static JButton makeButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(ACCENT_DARK); }
            public void mouseExited (java.awt.event.MouseEvent e) { btn.setBackground(ACCENT);      }
        });
        return btn;
    }

    /** Styled text field */
    public static JTextField makeField() {
        JTextField f = new JTextField();
        f.setFont(FONT_FIELD);
        f.setBackground(FIELD_BG);
        f.setForeground(TEXT_DARK);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(4, 8, 4, 8)));
        return f;
    }

    /** Section title label */
    public static JLabel makeTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(TEXT_DARK);
        lbl.setBorder(new EmptyBorder(0, 0, 14, 0));
        return lbl;
    }

    /** Regular label */
    public static JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }

    /** Output / result area */
    public static JTextArea makeOutputArea() {
        JTextArea ta = new JTextArea(10, 40);
        ta.setEditable(false);
        ta.setFont(new Font("Consolas", Font.PLAIN, 12));
        ta.setBackground(new Color(255, 250, 242));
        ta.setForeground(TEXT_DARK);
        ta.setBorder(new EmptyBorder(8, 8, 8, 8));
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        return ta;
    }

    /** Sidebar nav button */
    public static JButton makeSidebarButton(String text) {
        JButton btn = new JButton("  " + text);
        btn.setFont(FONT_SIDE);
        btn.setForeground(TEXT_LIGHT);
        btn.setBackground(BG_DARK);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 16, 12, 16));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(ACCENT_DARK); }
            public void mouseExited (java.awt.event.MouseEvent e) { btn.setBackground(BG_DARK);     }
        });
        return btn;
    }
}
