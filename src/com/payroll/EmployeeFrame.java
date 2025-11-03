package com.payroll;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeFrame extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;

    public EmployeeFrame() {
        setTitle("Employee Management");
        setSize(850,450);
        setLocationRelativeTo(null);
        init();
        loadEmployees(null);
    }

    private void init() {
        model = new DefaultTableModel(new String[]{"ID","First Name","Last Name","Email","Designation","Dept","Basic Salary"},0) {
            public boolean isCellEditable(int r,int c){ return false; }
        };
        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);

        JPanel top = new JPanel(new BorderLayout(8,8));
        txtSearch = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");

        JPanel leftTop = new JPanel();
        leftTop.add(new JLabel("Search (name/email):"));
        leftTop.add(txtSearch);
        leftTop.add(btnSearch);
        leftTop.add(btnRefresh);

        top.add(leftTop, BorderLayout.WEST);

        JPanel bottom = new JPanel();
        JButton btnAdd = new JButton("Add Employee");
        JButton btnEdit = new JButton("Edit Selected");
        JButton btnDelete = new JButton("Delete Selected");
        bottom.add(btnAdd); bottom.add(btnEdit); bottom.add(btnDelete);

        add(top, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> loadEmployees(txtSearch.getText().trim()));
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadEmployees(null); });
        btnAdd.addActionListener(e -> showAddDialog());
        btnEdit.addActionListener(e -> showEditDialog());
        btnDelete.addActionListener(e -> deleteSelected());
    }

    private void loadEmployees(String filter) {
        model.setRowCount(0);
        String sql = "SELECT e.emp_id, e.first_name, e.last_name, e.email, e.designation, d.name as dept, e.basic_salary " +
                "FROM employees e LEFT JOIN departments d ON e.department_id = d.dept_id ";
        if (filter != null && !filter.isEmpty()) {
            sql += "WHERE e.first_name LIKE ? OR e.last_name LIKE ? OR e.email LIKE ? ";
        }
        sql += "ORDER BY e.emp_id DESC";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (filter != null && !filter.isEmpty()) {
                String f = "%" + filter + "%";
                ps.setString(1, f); ps.setString(2, f); ps.setString(3, f);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("emp_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("designation"),
                        rs.getString("dept"),
                        rs.getBigDecimal("basic_salary")
                    });
                }
            }
        } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: "+ex.getMessage()); }
    }

    private List<DeptItem> loadDepartments() throws SQLException {
        List<DeptItem> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT dept_id, name FROM departments ORDER BY name")) {
            while (rs.next()) list.add(new DeptItem(rs.getInt(1), rs.getString(2)));
        }
        return list;
    }

    private void showAddDialog() {
        JTextField fn = new JTextField();
        JTextField ln = new JTextField();
        JTextField email = new JTextField();
        JTextField phone = new JTextField();
        JTextField desig = new JTextField();
        JTextField basic = new JTextField();

        JComboBox<DeptItem> cbDept = new JComboBox<>();
        try {
            for (DeptItem d : loadDepartments()) cbDept.addItem(d);
        } catch (SQLException ex) { ex.printStackTrace(); }

        Object[] fields = {
            "First Name:", fn,
            "Last Name:", ln,
            "Email:", email,
            "Phone:", phone,
            "Designation:", desig,
            "Department:", cbDept,
            "Basic Salary:", basic
        };
        int opt = JOptionPane.showConfirmDialog(this, fields, "Add Employee", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String sql = "INSERT INTO employees(first_name,last_name,email,phone,designation,department_id,basic_salary,hire_date) VALUES(?,?,?,?,?,?,?,CURDATE())";
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, fn.getText().trim());
                ps.setString(2, ln.getText().trim());
                ps.setString(3, email.getText().trim());
                ps.setString(4, phone.getText().trim());
                ps.setString(5, desig.getText().trim());
                DeptItem sel = (DeptItem) cbDept.getSelectedItem();
                if (sel == null) ps.setNull(6, java.sql.Types.INTEGER);
                else ps.setInt(6, sel.id);
                ps.setBigDecimal(7, new BigDecimal(basic.getText().trim()));
                ps.executeUpdate();
                loadEmployees(null);
            } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
        }
    }

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a row first"); return; }
        int id = (int) model.getValueAt(row, 0);

        // fetch employee from DB to get department_id
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM employees WHERE emp_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) { JOptionPane.showMessageDialog(this, "Employee not found"); return; }

                JTextField fn = new JTextField(rs.getString("first_name"));
                JTextField ln = new JTextField(rs.getString("last_name"));
                JTextField email = new JTextField(rs.getString("email"));
                JTextField desig = new JTextField(rs.getString("designation")==null?"":rs.getString("designation"));
                JTextField basic = new JTextField(rs.getBigDecimal("basic_salary")==null?"0":rs.getBigDecimal("basic_salary").toString());

                JComboBox<DeptItem> cbDept = new JComboBox<>();
                DeptItem selectedDept = null;
                for (DeptItem d : loadDepartments()) {
                    cbDept.addItem(d);
                    if (rs.getObject("department_id") != null && d.id == rs.getInt("department_id")) selectedDept = d;
                }
                if (selectedDept != null) cbDept.setSelectedItem(selectedDept);

                Object[] fields = {
                    "First Name:", fn,
                    "Last Name:", ln,
                    "Email:", email,
                    "Designation:", desig,
                    "Department:", cbDept,
                    "Basic Salary:", basic
                };
                int opt = JOptionPane.showConfirmDialog(this, fields, "Edit Employee", JOptionPane.OK_CANCEL_OPTION);
                if (opt == JOptionPane.OK_OPTION) {
                    String sql = "UPDATE employees SET first_name=?, last_name=?, email=?, designation=?, basic_salary=?, department_id=? WHERE emp_id=?";
                    try (PreparedStatement up = con.prepareStatement(sql)) {
                        up.setString(1, fn.getText().trim());
                        up.setString(2, ln.getText().trim());
                        up.setString(3, email.getText().trim());
                        up.setString(4, desig.getText().trim());
                        up.setBigDecimal(5, new BigDecimal(basic.getText().trim()));
                        DeptItem sel = (DeptItem) cbDept.getSelectedItem();
                        if (sel == null) up.setNull(6, java.sql.Types.INTEGER);
                        else up.setInt(6, sel.id);
                        up.setInt(7, id);
                        up.executeUpdate();
                        loadEmployees(null);
                    }
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a row first"); return; }
        int id = (int) model.getValueAt(row, 0);
        int c = JOptionPane.showConfirmDialog(this, "Delete employee ID "+id+" ?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM employees WHERE emp_id=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
                loadEmployees(null);
            } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
        }
    }

    // helper class for department combo
    private static class DeptItem {
        int id; String name;
        DeptItem(int id, String name) { this.id = id; this.name = name; }
        public String toString() { return id + " - " + name; }
    }
}

