package com.payroll;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginFrame() {
        setTitle("Payroll System - Login");
        setSize(350, 220);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initUI();
    }
public static void main(String[] args) {
    try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception e) {}

    SwingUtilities.invokeLater(() -> {
        new LoginFrame().setVisible(true);
    });
}

    private void initUI() {
        JPanel panel = new JPanel(null);
        UIStyle.setDefaultBackground(panel);

        JLabel lblUser = new JLabel("Username:");
        lblUser.setBounds(40, 40, 100, 25);
        panel.add(lblUser);

        txtUsername = new JTextField();
        txtUsername.setBounds(140, 40, 150, 25);
        panel.add(txtUsername);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(40, 80, 100, 25);
        panel.add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(140, 80, 150, 25);
        panel.add(txtPassword);

        btnLogin = UIStyle.createBlueButton("Login");
        btnLogin.setBounds(110, 130, 120, 35);
        panel.add(btnLogin);

        btnLogin.addActionListener(e -> authenticate());
        txtPassword.addActionListener(e -> authenticate());

        add(panel);
    }

    private void authenticate() {
        // ✅ Authentication logic remains same
        String uname = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (uname.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username and password");
            return;
        }

        String sql =
            "SELECT user_id, role, emp_id FROM users WHERE username=? AND password=?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, uname);
            ps.setString(2, pass);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("user_id");
                    String role = rs.getString("role");
                    Integer empId = (Integer) rs.getObject("emp_id");

                    if ("ADMIN".equalsIgnoreCase(role)) {
                        new DashboardFrame(uname, role, userId, empId).setVisible(true);
                    } else {
                        new EmployeeDashboardFrame(uname, role, userId, empId).setVisible(true);
                    }

                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials");
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
