package com.bukuku;

import java.awt.*;
import javax.swing.*;

public class Style {
    public static final Color PRIMARY = new Color(45, 94, 255);
    public static final Color DARK = new Color(32, 38, 57);
    public static final Color BG = new Color(245, 247, 252);
    public static final Color DANGER = new Color(220, 53, 69);

    public static void button(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 24));
        label.setForeground(DARK);
        return label;
    }
}
