package com.payroll;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class UserFrame extends JFrame {
    private DefaultTableModel model;
    private JTable table;

    public UserFrame() {
        setTitle("User Management");
        setSize(700,420);
        setLocationRelativeTo(null);
        init();
        loadUsers();
    }

    private void init() {
        model = new DefaultTableModel(new String[]{"ID","Username","Role","Employee ID"},0) {
            public boolean isCellEditable(int r,int c){ return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton btnAdd = new JButton("Add User");
        JButton btnEdit = new JButton("Edit Selected");
        JButton btnDelete = new JButton("Delete Selected");
        bottom.add(btnAdd); bottom.add(btnEdit); bottom.add(btnDelete);
        add(bottom, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addUser());
        btnEdit.addActionListener(e -> editUser());
        btnDelete.addActionListener(e -> deleteUser());
    }

    private void loadUsers() {
        model.setRowCount(0);
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM users ORDER BY user_id DESC")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("role"),
                    rs.getObject("emp_id")
                });
            }
        } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
    }

    private void addUser() {
        JTextField uname = new JTextField();
        JTextField pass = new JTextField();
        JComboBox<String> role = new JComboBox<>(new String[]{"ADMIN","EMPLOYEE"});
        JTextField empId = new JTextField();

        Object[] fields = {"Username:", uname, "Password:", pass, "Role:", role, "Employee ID:", empId};
        int opt = JOptionPane.showConfirmDialog(this, fields, "Add User", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement("INSERT INTO users(username,password,role,emp_id) VALUES(?,?,?,?)")) {
                ps.setString(1, uname.getText().trim());
                ps.setString(2, pass.getText().trim());
                ps.setString(3, role.getSelectedItem().toString());
                if (empId.getText().trim().isEmpty()) {
                 JOptionPane.showMessageDialog(this, "Employee ID is required!");
                return;
} else {
    ps.setInt(4, Integer.parseInt(empId.getText().trim()));
}

               
                ps.executeUpdate();
                loadUsers();
            } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
        }
    }

    private void editUser() {
        int r = table.getSelectedRow(); if (r == -1) { JOptionPane.showMessageDialog(this, "Select a user"); return; }
        int id = (int) model.getValueAt(r,0);
        String curUser = model.getValueAt(r,1).toString();
        String curRole = model.getValueAt(r,2).toString();
        Object empObj = model.getValueAt(r,3);

        JTextField uname = new JTextField(curUser);
        JTextField pass = new JTextField();
        JComboBox<String> role = new JComboBox<>(new String[]{"ADMIN","EMPLOYEE"});
        role.setSelectedItem(curRole);
        JTextField empId = new JTextField(empObj==null?"":empObj.toString());

        Object[] fields = {"Username:", uname, "New Password (leave blank to keep):", pass, "Role:", role, "Employee ID:", empId};
        int opt = JOptionPane.showConfirmDialog(this, fields, "Edit User", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            try (Connection con = DBUtil.getConnection()) {
                // Build SQL depending on whether password provided
                boolean hasPass = !pass.getText().trim().isEmpty();
                String sql = "UPDATE users SET username=?, role=?, emp_id=?";
                if (hasPass) sql += ", password=?";
                sql += " WHERE user_id=?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    int idx = 1;
                    ps.setString(idx++, uname.getText().trim());
                    ps.setString(idx++, role.getSelectedItem().toString());
                    if (empId.getText().trim().isEmpty()) ps.setNull(idx++, java.sql.Types.INTEGER);
                    else ps.setInt(idx++, Integer.parseInt(empId.getText().trim()));
                    if (hasPass) ps.setString(idx++, pass.getText().trim());
                    ps.setInt(idx++, id);
                    ps.executeUpdate();
                }
                loadUsers();
            } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
        }
    }

    private void deleteUser() {
        int r = table.getSelectedRow(); if (r == -1) { JOptionPane.showMessageDialog(this, "Select a user"); return; }
        int id = (int) model.getValueAt(r,0);
        int c = JOptionPane.showConfirmDialog(this, "Delete user ID " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM users WHERE user_id=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                loadUsers();
            } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
        }
    }
}
