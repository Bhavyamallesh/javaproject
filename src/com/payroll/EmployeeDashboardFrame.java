/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package com.payroll;

import javax.swing.*;
import java.awt.*;

public class EmployeeDashboardFrame extends JFrame {
    private String username;
    private String role;
    private int userId;
    private Integer empId;

    public EmployeeDashboardFrame(String username, String role, int userId, Integer empId) {
        this.username = username; this.role = role; this.userId = userId; this.empId = empId;
        setTitle("Payroll Dashboard - Employee");
        setSize(500,300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        init();
    }

    private void init() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel welcome = new JLabel("Welcome: " + username + " (" + role + ")", SwingConstants.CENTER);
        welcome.setFont(new Font("SansSerif", Font.BOLD, 16));
        welcome.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        panel.add(welcome, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2,2,10,10));
        grid.setBorder(BorderFactory.createEmptyBorder(20,40,20,40));

        JButton btnProfile = new JButton("My Profile");
        JButton btnAttendance = new JButton("My Attendance");
        JButton btnPayslip = new JButton("My Payslip");
        JButton btnLogout = new JButton("Logout");

        grid.add(btnProfile);
        grid.add(btnAttendance);
        grid.add(btnPayslip);
        grid.add(btnLogout);

        panel.add(grid, BorderLayout.CENTER);
        add(panel);

        btnProfile.addActionListener(e -> {
            if (empId != null) new EmployeeProfileFrame(empId).setVisible(true);
            else JOptionPane.showMessageDialog(this, "No employee linked to this account.");
        });
        btnAttendance.addActionListener(e -> {
            if (empId != null) new AttendanceFrame(empId).setVisible(true);
            else JOptionPane.showMessageDialog(this, "No employee linked to this account.");
        });
        btnPayslip.addActionListener(e -> {
            if (empId != null) new PayslipViewerFrame(empId).setVisible(true);
            else JOptionPane.showMessageDialog(this, "No employee linked to this account.");
        });
        btnLogout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
    }
}
