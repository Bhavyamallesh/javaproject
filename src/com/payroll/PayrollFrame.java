package com.payroll;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;

public class PayrollFrame extends JFrame {
    private int generatedByUserId;

    public PayrollFrame(int generatedByUserId) {
        this.generatedByUserId = generatedByUserId;
        setTitle("Generate Payroll");
        setSize(500,300);
        setLocationRelativeTo(null);
        init();
    }

    private void init() {
        JPanel p = new JPanel(new GridLayout(5,2,8,8));
        p.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        JTextField txtEmpId = new JTextField();
        JTextField txtMonth = new JTextField(String.valueOf(java.time.LocalDate.now().getMonthValue()));
        JTextField txtYear = new JTextField(String.valueOf(java.time.LocalDate.now().getYear()));
        JLabel lblGross = new JLabel("-");
        JLabel lblDeds = new JLabel("-");
        JLabel lblNet = new JLabel("-");

        p.add(new JLabel("Employee ID:")); p.add(txtEmpId);
        p.add(new JLabel("Month (1-12):")); p.add(txtMonth);
        p.add(new JLabel("Year:")); p.add(txtYear);
        p.add(new JLabel("Gross Salary:")); p.add(lblGross);
        p.add(new JLabel("Total Deductions:")); p.add(lblDeds);

        JButton btnCalc = new JButton("Calculate & Save Payroll");
        add(p, BorderLayout.CENTER);
        add(btnCalc, BorderLayout.SOUTH);

        btnCalc.addActionListener(e -> {
            try (Connection con = DBUtil.getConnection()) {
                int empId = Integer.parseInt(txtEmpId.getText().trim());
                int month = Integer.parseInt(txtMonth.getText().trim());
                int year = Integer.parseInt(txtYear.getText().trim());

                // fetch basic
                try (PreparedStatement ps1 = con.prepareStatement("SELECT basic_salary, first_name, last_name FROM employees WHERE emp_id=?")) {
                    ps1.setInt(1, empId);
                    try (ResultSet rs1 = ps1.executeQuery()) {
                        if (!rs1.next()) {
                            JOptionPane.showMessageDialog(this, "Employee not found");
                            return;
                        }
                        BigDecimal basic = rs1.getBigDecimal("basic_salary");
                        String empName = rs1.getString("first_name") + " " + rs1.getString("last_name");

                        // sum allowances (use monthly='Yes' if you only want monthly allowances)
                        BigDecimal allowances = BigDecimal.ZERO;
                        try (PreparedStatement ps2 = con.prepareStatement("SELECT COALESCE(SUM(amount),0) as tot FROM allowances WHERE emp_id=?")) {
                            ps2.setInt(1, empId);
                            try (ResultSet rs2 = ps2.executeQuery()) {
                                if (rs2.next()) allowances = rs2.getBigDecimal("tot");
                                if (allowances == null) allowances = BigDecimal.ZERO;
                            }
                        }

                        // sum deductions (monthly = Yes)
                        BigDecimal otherDeds = BigDecimal.ZERO;
                        try (PreparedStatement ps3 = con.prepareStatement("SELECT COALESCE(SUM(amount),0) as tot FROM deductions WHERE emp_id=? AND monthly='Yes'")) {
                            ps3.setInt(1, empId);
                            try (ResultSet rs3 = ps3.executeQuery()) {
                                if (rs3.next()) otherDeds = rs3.getBigDecimal("tot");
                                if (otherDeds == null) otherDeds = BigDecimal.ZERO;
                            }
                        }

                        // Example PF 12% & Tax 10% on basic
                        BigDecimal pf = basic.multiply(new BigDecimal("0.12")).setScale(2, BigDecimal.ROUND_HALF_UP);
                        BigDecimal tax = basic.multiply(new BigDecimal("0.10")).setScale(2, BigDecimal.ROUND_HALF_UP);

                        BigDecimal gross = basic.add(allowances);
                        BigDecimal totalDeds = pf.add(tax).add(otherDeds);
                        BigDecimal net = gross.subtract(totalDeds);

                        lblGross.setText(gross.toString());
                        lblDeds.setText(totalDeds.toString());
                        lblNet.setText(net.toString());

                        // Save payroll + details
                        con.setAutoCommit(false);
                        try (PreparedStatement insPayroll = con.prepareStatement(
                                "INSERT INTO payroll(emp_id,payroll_month,payroll_year,gross_salary,total_deductions,net_salary,generated_by) VALUES(?,?,?,?,?,?,?)",
                                Statement.RETURN_GENERATED_KEYS)) {
                            insPayroll.setInt(1, empId);
                            insPayroll.setInt(2, month);
                            insPayroll.setInt(3, year);
                            insPayroll.setBigDecimal(4, gross);
                            insPayroll.setBigDecimal(5, totalDeds);
                            insPayroll.setBigDecimal(6, net);
                            insPayroll.setInt(7, generatedByUserId);
                            insPayroll.executeUpdate();
                            try (ResultSet rkp = insPayroll.getGeneratedKeys()) {
                                int payrollId = -1;
                                if (rkp.next()) payrollId = rkp.getInt(1);

                                // insert payroll details (4 placeholders — fixed)
                                try (PreparedStatement pd = con.prepareStatement(
                                        "INSERT INTO payroll_details(payroll_id,component_name,amount,type) VALUES(?,?,?,?)")) {
                                    // Basic
                                    pd.setInt(1, payrollId);
                                    pd.setString(2, "Basic Salary");
                                    pd.setBigDecimal(3, basic);
                                    pd.setString(4, "EARNING");
                                    pd.executeUpdate();

                                    // Allowances
                                    pd.setInt(1, payrollId);
                                    pd.setString(2, "Allowances");
                                    pd.setBigDecimal(3, allowances);
                                    pd.setString(4, "EARNING");
                                    pd.executeUpdate();

                                    // PF
                                    pd.setInt(1, payrollId);
                                    pd.setString(2, "PF (12%)");
                                    pd.setBigDecimal(3, pf);
                                    pd.setString(4, "DEDUCTION");
                                    pd.executeUpdate();

                                    // Tax
                                    pd.setInt(1, payrollId);
                                    pd.setString(2, "Tax (10%)");
                                    pd.setBigDecimal(3, tax);
                                    pd.setString(4, "DEDUCTION");
                                    pd.executeUpdate();

                                    // Other deductions
                                    pd.setInt(1, payrollId);
                                    pd.setString(2, "Other Deductions");
                                    pd.setBigDecimal(3, otherDeds);
                                    pd.setString(4, "DEDUCTION");
                                    pd.executeUpdate();
                                }
                            }
                            con.commit();
                        } catch (SQLException ex) {
                            con.rollback();
                            throw ex;
                        } finally {
                            con.setAutoCommit(true);
                        }

                        JOptionPane.showMessageDialog(this, "Payroll generated for " + empName + ". Net: " + net.toString());
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });
    }
}
