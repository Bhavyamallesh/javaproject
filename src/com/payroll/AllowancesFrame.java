package com.payroll;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;

public class AllowancesFrame extends JFrame {
    private DefaultTableModel model;
    private JTable table;

    public AllowancesFrame() {
        setTitle("Allowances Management");
        setSize(700,420);
        setLocationRelativeTo(null);
        init();
        loadAllowances();
    }

    private void init() {
        model = new DefaultTableModel(new String[]{"ID","Employee ID","Name","Amount","Monthly"},0) {
            public boolean isCellEditable(int r,int c){ return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton btnAdd = new JButton("Add Allowance");
        JButton btnDelete = new JButton("Delete Selected");
        bottom.add(btnAdd); bottom.add(btnDelete);
        add(bottom, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addAllowance());
        btnDelete.addActionListener(e -> deleteSelected());
    }

    private void loadAllowances() {
        model.setRowCount(0);
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM allowances ORDER BY allowance_id DESC")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("allowance_id"),
                    rs.getInt("emp_id"),
                    rs.getString("name"),
                    rs.getBigDecimal("amount"),
                    rs.getString("monthly")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage());
        }
    }

    private void addAllowance() {
        JTextField empId = new JTextField();
        JTextField name = new JTextField();
        JTextField amount = new JTextField();
        JComboBox<String> monthly = new JComboBox<>(new String[]{"Yes","No"});
        Object[] fields = {"Employee ID:", empId, "Allowance Name:", name, "Amount:", amount, "Monthly?", monthly};
        int opt = JOptionPane.showConfirmDialog(this, fields, "Add Allowance", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement("INSERT INTO allowances(emp_id,name,amount,monthly) VALUES(?,?,?,?)")) {
                ps.setInt(1, Integer.parseInt(empId.getText().trim()));
                ps.setString(2, name.getText().trim());
                ps.setBigDecimal(3, new java.math.BigDecimal(amount.getText().trim()));
                ps.setString(4, monthly.getSelectedItem().toString());
                ps.executeUpdate();
                loadAllowances();
            } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
        }
    }

    private void deleteSelected() {
        int r = table.getSelectedRow(); if (r == -1) { JOptionPane.showMessageDialog(this, "Select an allowance"); return; }
        int id = (int) model.getValueAt(r,0);
        int c = JOptionPane.showConfirmDialog(this, "Delete allowance ID "+id+"?","Confirm",JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM allowances WHERE allowance_id=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                loadAllowances();
            } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
        }
    }
}
