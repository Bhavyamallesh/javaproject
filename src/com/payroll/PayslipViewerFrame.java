package com.payroll;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.*;

public class PayslipViewerFrame extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private JTextField txtEmpId, txtMonth, txtYear;

    // Default constructor: shows all payrolls
    public PayslipViewerFrame() {
        setTitle("Payslip / Payroll History");
        setSize(900,500);
        setLocationRelativeTo(null);
        init();
        loadPayrolls(null, null, null);
    }

    // Constructor to show payrolls for a specific employee
    public PayslipViewerFrame(Integer empId) {
        setTitle("Payslip / Payroll History");
        setSize(900,500);
        setLocationRelativeTo(null);
        init(); // initialize UI
        if (empId != null) {
            txtEmpId.setText(empId.toString());
            loadPayrolls(empId.toString(), null, null);
        } else {
            loadPayrolls(null, null, null);
        }
    }

    private void init() {
        model = new DefaultTableModel(
            new String[]{"Payroll ID","Emp ID","Month","Year","Gross","Deductions","Net","Generated At"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);

        JPanel top = new JPanel();
        txtEmpId = new JTextField(6);
        txtMonth = new JTextField(4);
        txtYear = new JTextField(6);
        JButton btnFilter = new JButton("Filter");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnExport = new JButton("Export CSV");

        top.add(new JLabel("Emp ID:")); top.add(txtEmpId);
        top.add(new JLabel("Month:")); top.add(txtMonth);
        top.add(new JLabel("Year:")); top.add(txtYear);
        top.add(btnFilter); top.add(btnRefresh); top.add(btnExport);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Filter button
        btnFilter.addActionListener(e -> loadPayrolls(txtEmpId.getText().trim(), txtMonth.getText().trim(), txtYear.getText().trim()));

        // Refresh button
        btnRefresh.addActionListener(e -> {
            txtEmpId.setText(""); txtMonth.setText(""); txtYear.setText("");
            loadPayrolls(null, null, null);
        });

        // Export CSV button
        btnExport.addActionListener(e -> exportCSV());
    }

    // Load payrolls with optional filters
    private void loadPayrolls(String empId, String month, String year) {
        model.setRowCount(0); // clear table

        StringBuilder sql = new StringBuilder("SELECT * FROM payroll WHERE 1=1");
        if (empId != null && !empId.isEmpty()) sql.append(" AND emp_id = ?");
        if (month != null && !month.isEmpty()) sql.append(" AND payroll_month = ?");
        if (year != null && !year.isEmpty()) sql.append(" AND payroll_year = ?");
        sql.append(" ORDER BY generated_at DESC");

        try (Connection con = DBUtil.getConnection();
             PreparedStatement pst = con.prepareStatement(sql.toString())) {

            int idx = 1;
            if (empId != null && !empId.isEmpty()) pst.setInt(idx++, Integer.parseInt(empId));
            if (month != null && !month.isEmpty()) pst.setInt(idx++, Integer.parseInt(month));
            if (year != null && !year.isEmpty()) pst.setInt(idx++, Integer.parseInt(year));

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("payroll_id"),
                        rs.getInt("emp_id"),
                        rs.getInt("payroll_month"),
                        rs.getInt("payroll_year"),
                        rs.getBigDecimal("gross_salary"),
                        rs.getBigDecimal("total_deductions"),
                        rs.getBigDecimal("net_salary"),
                        rs.getTimestamp("generated_at")
                    });
                }
            }

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Employee ID, Month, Year must be numbers.");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // Export table data to CSV
    private void exportCSV() {
        JFileChooser chooser = new JFileChooser();
        int opt = chooser.showSaveDialog(this);
        if (opt == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(chooser.getSelectedFile()))) {
                // header
                for (int c = 0; c < model.getColumnCount(); c++) {
                    if (c > 0) pw.print(",");
                    pw.print(model.getColumnName(c));
                }
                pw.println();
                // rows
                for (int r = 0; r < model.getRowCount(); r++) {
                    for (int c = 0; c < model.getColumnCount(); c++) {
                        if (c > 0) pw.print(",");
                        pw.print(model.getValueAt(r,c));
                    }
                    pw.println();
                }
                JOptionPane.showMessageDialog(this, "Exported OK");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Export error: " + ex.getMessage());
            }
        }
    }

    // Test main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PayslipViewerFrame().setVisible(true));
    }
}
