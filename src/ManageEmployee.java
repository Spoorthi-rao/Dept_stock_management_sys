import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ManageEmployee extends JFrame implements ActionListener {

    JComboBox<String> deptFilter;
    JTable empTable;
    DefaultTableModel model;
    JButton addBtn, updateBtn, deleteBtn, refreshBtn;

    public ManageEmployee() {
        setTitle("Manage Employees");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(240, 248, 255));

        JLabel title = new JLabel("Manage Employees");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBounds(300, 10, 200, 30);
        add(title);

        JLabel deptLabel = new JLabel("Filter by Department:");
        deptLabel.setBounds(50, 50, 150, 25);
        add(deptLabel);

        deptFilter = new JComboBox<>();
        deptFilter.setBounds(200, 50, 200, 25);
        add(deptFilter);
        fillDepartmentList();
        deptFilter.addActionListener(e -> populateEmployees(getSelectedDeptId()));

        // Table setup
        model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"Emp ID", "Name", "Designation", "Dept Name"});
        empTable = new JTable(model);
        JScrollPane scroll = new JScrollPane(empTable);
        scroll.setBounds(50, 90, 700, 300);
        add(scroll);

        // Buttons
        addBtn = new JButton("Add");
        addBtn.setBounds(50, 400, 100, 30);
        addBtn.setBackground(new Color(60, 179, 113));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.addActionListener(this);
        add(addBtn);

        updateBtn = new JButton("Update");
        updateBtn.setBounds(180, 400, 100, 30);
        updateBtn.setBackground(new Color(255, 165, 0));
        updateBtn.setForeground(Color.WHITE);
        updateBtn.setFocusPainted(false);
        updateBtn.addActionListener(this);
        add(updateBtn);

        deleteBtn = new JButton("Delete");
        deleteBtn.setBounds(310, 400, 100, 30);
        deleteBtn.setBackground(new Color(220, 20, 60));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);
        deleteBtn.addActionListener(this);
        add(deleteBtn);

        refreshBtn = new JButton("Refresh");
        refreshBtn.setBounds(440, 400, 100, 30);
        refreshBtn.setBackground(new Color(70, 130, 180));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(e -> populateEmployees(getSelectedDeptId()));
        add(refreshBtn);

        populateEmployees(0);

        setVisible(true);
    }

    private void fillDepartmentList() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");

            deptFilter.addItem("All Departments");
            String sql = "SELECT dept_id, dept_name FROM department";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                deptFilter.addItem(rs.getInt("dept_id") + " - " + rs.getString("dept_name"));
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage());
        }
    }

    private int getSelectedDeptId() {
        String selected = (String) deptFilter.getSelectedItem();
        if (selected.equals("All Departments")) return 0;
        return Integer.parseInt(selected.split(" - ")[0]);
    }

    private void populateEmployees(int deptId) {
        model.setRowCount(0);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");

            String sql = "SELECT e.emp_id, e.emp_name, e.designation, d.dept_name " +
                         "FROM employee e JOIN department d ON e.dept_id = d.dept_id ";
            if (deptId != 0) sql += "WHERE e.dept_id = " + deptId;
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("emp_id"),
                        rs.getString("emp_name"),
                        rs.getString("designation"),
                        rs.getString("dept_name")
                });
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) {
            showAddEmployeeDialog();
        } else if (e.getSource() == updateBtn) {
            int row = empTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select an employee to update!");
                return;
            }
            int empId = (int) model.getValueAt(row, 0);
            showUpdateEmployeeDialog(empId);
        } else if (e.getSource() == deleteBtn) {
            int row = empTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select an employee to delete!");
                return;
            }
            int empId = (int) model.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete Employee ID: " + empId + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                    Connection conn = DriverManager.getConnection(
                            "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");
                    String sql = "DELETE FROM employee WHERE emp_id=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setInt(1, empId);
                    ps.executeUpdate();
                    conn.close();
                    populateEmployees(getSelectedDeptId());
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
                }
            }
        }
    }

    private void showAddEmployeeDialog() {
        JDialog dialog = new JDialog(this, "Add Employee", true);
        dialog.setSize(400, 300);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(this);

        JLabel nameLbl = new JLabel("Name:");
        nameLbl.setBounds(50, 30, 100, 25);
        dialog.add(nameLbl);

        JTextField nameField = new JTextField();
        nameField.setBounds(150, 30, 180, 25);
        dialog.add(nameField);

        JLabel desLbl = new JLabel("Designation:");
        desLbl.setBounds(50, 70, 100, 25);
        dialog.add(desLbl);

        JTextField desField = new JTextField();
        desField.setBounds(150, 70, 180, 25);
        dialog.add(desField);

        JLabel deptLbl = new JLabel("Department:");
        deptLbl.setBounds(50, 110, 100, 25);
        dialog.add(deptLbl);

        JComboBox<String> deptCombo = new JComboBox<>();
        deptCombo.setBounds(150, 110, 180, 25);
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");
            String sql = "SELECT dept_id, dept_name FROM department";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                deptCombo.addItem(rs.getInt("dept_id") + " - " + rs.getString("dept_name"));
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        dialog.add(deptCombo);

        JButton saveBtn = new JButton("Save");
        saveBtn.setBounds(150, 180, 100, 30);
        saveBtn.addActionListener(ev -> {
            String name = nameField.getText();
            String des = desField.getText();
            int deptId = Integer.parseInt(deptCombo.getSelectedItem().toString().split(" - ")[0]);
            if (name.isEmpty() || des.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required!");
                return;
            }
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");
                String sql = "INSERT INTO employee (emp_name, designation, dept_id) VALUES (?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, name);
                ps.setString(2, des);
                ps.setInt(3, deptId);
                ps.executeUpdate();
                conn.close();
                populateEmployees(getSelectedDeptId());
                dialog.dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "DB Error: " + ex.getMessage());
            }
        });
        dialog.add(saveBtn);

        dialog.setVisible(true);
    }

    private void showUpdateEmployeeDialog(int empId) {
        JDialog dialog = new JDialog(this, "Update Employee", true);
        dialog.setSize(400, 300);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(this);

        JTextField nameField = new JTextField();
        JTextField desField = new JTextField();
        JComboBox<String> deptCombo = new JComboBox<>();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");

            // Fetch employee
            String sql = "SELECT * FROM employee WHERE emp_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, empId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nameField.setText(rs.getString("emp_name"));
                desField.setText(rs.getString("designation"));
            }

            // Fill dept combo
            sql = "SELECT dept_id, dept_name FROM department";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                deptCombo.addItem(rs.getInt("dept_id") + " - " + rs.getString("dept_name"));
            }

            // Select current department
            sql = "SELECT dept_id FROM employee WHERE emp_id=?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, empId);
            rs = ps.executeQuery();
            if (rs.next()) {
                int currDept = rs.getInt("dept_id");
                for (int i = 0; i < deptCombo.getItemCount(); i++) {
                    if (deptCombo.getItemAt(i).toString().startsWith(currDept + " -")) {
                        deptCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        JLabel nameLbl = new JLabel("Name:");
        nameLbl.setBounds(50, 30, 100, 25);
        dialog.add(nameLbl);
        nameField.setBounds(150, 30, 180, 25);
        dialog.add(nameField);

        JLabel desLbl = new JLabel("Designation:");
        desLbl.setBounds(50, 70, 100, 25);
        dialog.add(desLbl);
        desField.setBounds(150, 70, 180, 25);
        dialog.add(desField);

        JLabel deptLbl = new JLabel("Department:");
        deptLbl.setBounds(50, 110, 100, 25);
        dialog.add(deptLbl);
        deptCombo.setBounds(150, 110, 180, 25);
        dialog.add(deptCombo);

        JButton saveBtn = new JButton("Update");
        saveBtn.setBounds(150, 180, 100, 30);
        saveBtn.addActionListener(ev -> {
            String name = nameField.getText();
            String des = desField.getText();
            int deptId = Integer.parseInt(deptCombo.getSelectedItem().toString().split(" - ")[0]);
            if (name.isEmpty() || des.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required!");
                return;
            }
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");
                String sql = "UPDATE employee SET emp_name=?, designation=?, dept_id=? WHERE emp_id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, name);
                ps.setString(2, des);
                ps.setInt(3, deptId);
                ps.setInt(4, empId);
                ps.executeUpdate();
                conn.close();
                populateEmployees(getSelectedDeptId());
                dialog.dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "DB Error: " + ex.getMessage());
            }
        });
        dialog.add(saveBtn);

        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        new ManageEmployee();
    }
}
