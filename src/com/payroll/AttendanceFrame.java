package com.payroll;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AttendanceFrame extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private Integer filterEmpId = null;
    private boolean isAdmin = false;

    // ADMIN VIEW
    public AttendanceFrame() {
        this.isAdmin = true;
        setTitle("Attendance Management - Admin");
        setSize(800, 450);
        setLocationRelativeTo(null);
        init(null);
        loadAttendance(null);
    }

    // EMPLOYEE VIEW
    public AttendanceFrame(Integer empId) {
        this.isAdmin = false;
        this.filterEmpId = empId;

        setTitle("My Attendance - Employee " + empId);
        setSize(800, 450);
        setLocationRelativeTo(null);
        init(empId);
        loadAttendance(empId);
    }

    private void init(Integer empId) {

        model = new DefaultTableModel(new String[]{"ID","Employee ID","Date","Status"},0) {
            public boolean isCellEditable(int r,int c){ return false; }
        };

        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel();

        JButton btnAdd = new JButton("Mark Attendance");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Delete");
        JButton btnRefresh = new JButton("Refresh");

        // ✅ Admin controls
        if (isAdmin) {
            bottom.add(btnAdd);
            bottom.add(btnEdit);
            bottom.add(btnDelete);
        }

        // ✅ Refresh for both
        bottom.add(btnRefresh);

        add(bottom, BorderLayout.SOUTH);

        // ✅ Admin event handlers
        if (isAdmin) {
            btnAdd.addActionListener(e -> markAttendance());
            btnEdit.addActionListener(e -> editAttendance());
            btnDelete.addActionListener(e -> deleteAttendance());
        }

        btnRefresh.addActionListener(e -> loadAttendance(filterEmpId));
    }

    private void loadAttendance(Integer empId) {
        model.setRowCount(0);
        String sql = "SELECT * FROM attendance ";
        if (empId != null) sql += " WHERE emp_id = ? ";
        sql += " ORDER BY att_date DESC";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (empId != null) ps.setInt(1, empId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("att_id"),
                            rs.getInt("emp_id"),
                            rs.getDate("att_date"),
                            rs.getString("status")
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage());
        }
    }

    // ✅ ADD (MARK ATTENDANCE)
    private void markAttendance() {

        JTextField empField = new JTextField();
        JTextField dateField = new JTextField(java.time.LocalDate.now().toString());
        JComboBox<String> status = new JComboBox<>(new String[]{"P","A","L"});

        Object[] fields = {
                "Employee ID:", empField,
                "Date:", dateField,
                "Status:", status
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Mark Attendance", JOptionPane.OK_CANCEL_OPTION);

        if (opt == JOptionPane.OK_OPTION) {
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "INSERT INTO attendance(emp_id, att_date, status) VALUES (?,?,?)"
                 )) {

                ps.setInt(1, Integer.parseInt(empField.getText().trim()));
                ps.setDate(2, Date.valueOf(dateField.getText().trim()));
                ps.setString(3, status.getSelectedItem().toString());
                ps.executeUpdate();

                loadAttendance(filterEmpId);

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage());
            }
        }
    }

    // ✅ EDIT ATTENDANCE
    private void editAttendance() {

        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to edit!");
            return;
        }

        int attId = (int) model.getValueAt(row, 0);
        int empId = (int) model.getValueAt(row, 1);
        String date = model.getValueAt(row, 2).toString();
        String statusVal = model.getValueAt(row, 3).toString();

        JTextField empField = new JTextField(String.valueOf(empId));
        JTextField dateField = new JTextField(date);
        JComboBox<String> status = new JComboBox<>(new String[]{"P","A","L"});
        status.setSelectedItem(statusVal);

        Object[] fields = {
                "Employee ID:", empField,
                "Date:", dateField,
                "Status:", status
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Edit Attendance", JOptionPane.OK_CANCEL_OPTION);

        if (opt == JOptionPane.OK_OPTION) {
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "UPDATE attendance SET emp_id=?, att_date=?, status=? WHERE att_id=?"
                 )) {

                ps.setInt(1, Integer.parseInt(empField.getText().trim()));
                ps.setDate(2, Date.valueOf(dateField.getText().trim()));
                ps.setString(3, status.getSelectedItem().toString());
                ps.setInt(4, attId);

                ps.executeUpdate();
                loadAttendance(filterEmpId);

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage());
            }
        }
    }

    // ✅ DELETE ATTENDANCE
    private void deleteAttendance() {

        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to delete!");
            return;
        }

        int attId = (int) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this record?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM attendance WHERE att_id=?")) {

                ps.setInt(1, attId);
                ps.executeUpdate();
                loadAttendance(filterEmpId);

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage());
            }
        }
    }
}
