/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package com.payroll;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DeductionsFrame extends JFrame {
    private DefaultTableModel model;
    private JTable table;

    public DeductionsFrame() {
        setTitle("Deductions Management");
        setSize(700, 420);
        setLocationRelativeTo(null);
        init();
        loadDeductions();
    }

    private void init() {
        model = new DefaultTableModel(new String[]{"ID", "Employee ID", "Name", "Amount", "Monthly"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton btnAdd = new JButton("Add Deduction");
        JButton btnDelete = new JButton("Delete Selected");
        bottom.add(btnAdd);
        bottom.add(btnDelete);
        add(bottom, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addDeduction());
        btnDelete.addActionListener(e -> deleteSelected());
    }

    private void loadDeductions() {
        model.setRowCount(0);
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM deductions ORDER BY deduction_id DESC")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("deduction_id"),
                        rs.getInt("emp_id"),
                        rs.getString("name"),
                        rs.getBigDecimal("amount"),
                        rs.getString("monthly")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void addDeduction() {
        JTextField empId = new JTextField();
        JTextField name = new JTextField();
        JTextField amount = new JTextField();
        String[] monthlyOptions = {"Yes", "No"};
        JComboBox<String> monthly = new JComboBox<>(monthlyOptions);

        Object[] fields = {
                "Employee ID:", empId,
                "Deduction Name:", name,
                "Amount:", amount,
                "Monthly?", monthly
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Add Deduction", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "INSERT INTO deductions(emp_id, name, amount, monthly) VALUES (?, ?, ?, ?)")) {
                ps.setInt(1, Integer.parseInt(empId.getText().trim()));
                ps.setString(2, name.getText().trim());
                ps.setBigDecimal(3, new java.math.BigDecimal(amount.getText().trim()));
                ps.setString(4, monthly.getSelectedItem().toString());
                ps.executeUpdate();
                loadDeductions();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void deleteSelected() {
        int r = table.getSelectedRow();
        if (r == -1) {
            JOptionPane.showMessageDialog(this, "Select a deduction");
            return;
        }
        int id = (int) model.getValueAt(r, 0);
        int c = JOptionPane.showConfirmDialog(this, "Delete deduction ID " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM deductions WHERE deduction_id=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                loadDeductions();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
}
