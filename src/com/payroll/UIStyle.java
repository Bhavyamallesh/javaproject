package com.payroll;

import javax.swing.*;
import java.awt.*;

public class UIStyle {

    // ✅ Blue glossy rounded button style
    public static JButton createBlueButton(String text) {
        JButton btn = new JButton(text);

        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 15));
        btn.setForeground(Color.BLACK);
        btn.setBorder(BorderFactory.createEmptyBorder());
        btn.setPreferredSize(new Dimension(200, 60));

        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(220, 235, 250),
                        0, c.getHeight(), new Color(185, 205, 230)
                );

                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20);

                super.paint(g2, c);
            }
        });

        return btn;
    }

    // ✅ Set global white background (like old UI)
    public static void setDefaultBackground(Container c) {
        c.setBackground(Color.WHITE);
    }
}
