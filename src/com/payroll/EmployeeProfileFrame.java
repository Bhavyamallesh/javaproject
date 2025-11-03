/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package com.payroll;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class EmployeeProfileFrame extends JFrame {
    private int empId;
    private JLabel lblInfo;

    public EmployeeProfileFrame(int empId) {
        this.empId = empId;
        setTitle("My Profile - Employee ID " + empId);
        setSize(450,300);
        setLocationRelativeTo(null);
        init();
        loadProfile();
    }

    private void init() {
        lblInfo = new JLabel();
        lblInfo.setVerticalAlignment(SwingConstants.TOP);
        add(new JScrollPane(lblInfo), BorderLayout.CENTER);
    }

    private void loadProfile() {
        String sql = "SELECT e.*, d.name as dept FROM employees e LEFT JOIN departments d ON e.department_id=d.dept_id WHERE emp_id=?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    StringBuilder sb = new StringBuilder("<html><body style='font-family:sans-serif'>");
                    sb.append("<h3>").append(rs.getString("first_name")).append(" ").append(rs.getString("last_name")).append("</h3>");
                    sb.append("<b>Email:</b> ").append(rs.getString("email")).append("<br>");
                    sb.append("<b>Phone:</b> ").append(rs.getString("phone")).append("<br>");
                    sb.append("<b>Designation:</b> ").append(rs.getString("designation")).append("<br>");
                    sb.append("<b>Department:</b> ").append(rs.getString("dept")).append("<br>");
                    sb.append("<b>Basic Salary:</b> ").append(rs.getBigDecimal("basic_salary")).append("<br>");
                    sb.append("</body></html>");
                    lblInfo.setText(sb.toString());
                } else {
                    lblInfo.setText("Employee not found.");
                }
            }
        } catch (SQLException ex) { ex.printStackTrace(); lblInfo.setText("Error: "+ex.getMessage()); }
    }
}
