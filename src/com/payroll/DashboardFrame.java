/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package com.payroll;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {
    private String username;
    private String role;
    private int userId;
    private Integer empId;

    public DashboardFrame(String username, String role, int userId, Integer empId) {
        this.username = username; this.role = role; this.userId = userId; this.empId = empId;
        setTitle("Payroll Dashboard - Admin");
        setSize(700,420);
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

        JPanel grid = new JPanel(new GridLayout(3,3,15,15));
        grid.setBorder(BorderFactory.createEmptyBorder(20,40,20,40));

        JButton btnEmployees = new JButton("Manage Employees");
        JButton btnUsers = new JButton("Manage Users");
        JButton btnAttendance = new JButton("Attendance");
        JButton btnAllowances = new JButton("Allowances");
        JButton btnDeductions = new JButton("Deductions");
        JButton btnPayroll = new JButton("Generate Payroll");
        JButton btnPayslip = new JButton("Payslip Viewer");
        JButton btnReports = new JButton("Reports");
        JButton btnLogout = new JButton("Logout");

        grid.add(btnEmployees);
        grid.add(btnUsers);
        grid.add(btnAttendance);
        grid.add(btnAllowances);
        grid.add(btnDeductions);
        grid.add(btnPayroll);
        grid.add(btnPayslip);
        grid.add(btnReports);
        grid.add(btnLogout);

        panel.add(grid, BorderLayout.CENTER);
        add(panel);

        btnEmployees.addActionListener(e -> new EmployeeFrame().setVisible(true));
        btnUsers.addActionListener(e -> new UserFrame().setVisible(true));
        btnAttendance.addActionListener(e -> new AttendanceFrame().setVisible(true));
        btnAllowances.addActionListener(e -> new AllowancesFrame().setVisible(true));
        btnDeductions.addActionListener(e -> new DeductionsFrame().setVisible(true));
        btnPayroll.addActionListener(e -> new PayrollFrame(userId).setVisible(true));
        btnPayslip.addActionListener(e -> new PayslipViewerFrame().setVisible(true));
        btnReports.addActionListener(e -> new ReportFrame().setVisible(true));
        btnLogout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
    }
}
