import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;

public class EmployeePage extends JFrame {

    JTable empTable;
    DefaultTableModel model;
    JTextField nameField, designationField;
    JComboBox<String> deptCombo;
    JButton addBtn, updateBtn, deleteBtn, refreshBtn, backBtn;
    ArrayList<Integer> deptIds; // store corresponding dept_id

    public EmployeePage() {
        setTitle("Employee Management");
        setSize(800, 550);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel title = new JLabel("Employee Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBounds(250, 10, 300, 30);
        add(title);

        // Table
        model = new DefaultTableModel();
        model.addColumn("Employee ID");
        model.addColumn("Employee Name");
        model.addColumn("Designation");
        model.addColumn("Department");

        empTable = new JTable(model);
        JScrollPane scroll = new JScrollPane(empTable);
        scroll.setBounds(50, 60, 680, 250);
        add(scroll);

        // Form labels
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(50, 330, 100, 25);
        add(nameLabel);

        JLabel designationLabel = new JLabel("Designation:");
        designationLabel.setBounds(50, 370, 100, 25);
        add(designationLabel);

        JLabel deptLabel = new JLabel("Department:");
        deptLabel.setBounds(50, 410, 100, 25);
        add(deptLabel);

        // Form fields
        nameField = new JTextField();
        nameField.setBounds(150, 330, 200, 25);
        add(nameField);

        designationField = new JTextField();
        designationField.setBounds(150, 370, 200, 25);
        add(designationField);

        deptCombo = new JComboBox<>();
        deptCombo.setBounds(150, 410, 200, 25);
        add(deptCombo);

        // Buttons
        addBtn = new JButton("Add");
        addBtn.setBounds(400, 330, 80, 25);
        add(addBtn);

        updateBtn = new JButton("Update");
        updateBtn.setBounds(490, 330, 90, 25);
        add(updateBtn);

        deleteBtn = new JButton("Delete");
        deleteBtn.setBounds(400, 370, 80, 25);
        add(deleteBtn);

        refreshBtn = new JButton("Refresh");
        refreshBtn.setBounds(490, 370, 90, 25);
        add(refreshBtn);

        backBtn = new JButton("Back to Dashboard");
        backBtn.setBounds(300, 450, 180, 30);
        add(backBtn);

        // Load data
        loadDepartments();
        loadTable();

        // Button actions
        addBtn.addActionListener(e -> addEmployee());
        updateBtn.addActionListener(e -> updateEmployee());
        deleteBtn.addActionListener(e -> deleteEmployee());
        refreshBtn.addActionListener(e -> loadTable());
        backBtn.addActionListener(e -> {
            dispose();
            new Dashboard();
        });

        // Row click
        empTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int selected = empTable.getSelectedRow();
                if (selected >= 0) {
                    nameField.setText(model.getValueAt(selected, 1).toString());
                    designationField.setText(model.getValueAt(selected, 2).toString());
                    String deptName = model.getValueAt(selected, 3).toString();
                    deptCombo.setSelectedItem(deptName);
                }
            }
        });

        setVisible(true);
    }

    private Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/dept_stock",
                "root",
                "Spoorthi@14"
        );
    }

    private void loadDepartments() {
        deptCombo.removeAllItems();
        deptIds = new ArrayList<>();
        try (Connection conn = getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM department");
            while (rs.next()) {
                deptIds.add(rs.getInt("dept_id"));
                deptCombo.addItem(rs.getString("dept_name"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading departments: " + e.getMessage());
        }
    }

    private void loadTable() {
        model.setRowCount(0);
        try (Connection conn = getConnection()) {
            String query = "SELECT e.emp_id, e.emp_name, e.designation, d.dept_name " +
                    "FROM employee e JOIN department d ON e.dept_id = d.dept_id";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("emp_id"),
                        rs.getString("emp_name"),
                        rs.getString("designation"),
                        rs.getString("dept_name")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading employees: " + e.getMessage());
        }
    }

    private void addEmployee() {
        String name = nameField.getText().trim();
        String desig = designationField.getText().trim();
        int deptIndex = deptCombo.getSelectedIndex();
        if (name.isEmpty() || desig.isEmpty() || deptIndex < 0) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }
        int deptId = deptIds.get(deptIndex);
        try (Connection conn = getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO employee (emp_name, designation, dept_id) VALUES (?, ?, ?)");
            ps.setString(1, name);
            ps.setString(2, desig);
            ps.setInt(3, deptId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Employee added successfully!");
            nameField.setText("");
            designationField.setText("");
            loadTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding employee: " + e.getMessage());
        }
    }

    private void updateEmployee() {
        int selected = empTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select an employee to update!");
            return;
        }
        int empId = (int) model.getValueAt(selected, 0);
        String name = nameField.getText().trim();
        String desig = designationField.getText().trim();
        int deptIndex = deptCombo.getSelectedIndex();
        if (name.isEmpty() || desig.isEmpty() || deptIndex < 0) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }
        int deptId = deptIds.get(deptIndex);
        try (Connection conn = getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE employee SET emp_name=?, designation=?, dept_id=? WHERE emp_id=?");
            ps.setString(1, name);
            ps.setString(2, desig);
            ps.setInt(3, deptId);
            ps.setInt(4, empId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Employee updated successfully!");
            nameField.setText("");
            designationField.setText("");
            loadTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating employee: " + e.getMessage());
        }
    }

    private void deleteEmployee() {
        int selected = empTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select an employee to delete!");
            return;
        }
        int empId = (int) model.getValueAt(selected, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this employee?");
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = getConnection()) {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM employee WHERE emp_id=?");
                ps.setInt(1, empId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Employee deleted successfully!");
                nameField.setText("");
                designationField.setText("");
                loadTable();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting employee: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        new EmployeePage();
    }
}
