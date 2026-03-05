import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class EmployeeTracker extends JFrame implements ActionListener {

    JComboBox<String> empCombo;
    JButton showBtn;
    JTable table;
    DefaultTableModel model;

    public EmployeeTracker() {
        setTitle("Employee Tracker");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(240, 248, 255));

        JLabel title = new JLabel("Track Items Issued to Employees");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBounds(200, 20, 400, 30);
        add(title);

        JLabel empLabel = new JLabel("Select Employee:");
        empLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        empLabel.setBounds(50, 70, 120, 25);
        add(empLabel);

        empCombo = new JComboBox<>();
        empCombo.setBounds(180, 70, 200, 25);
        add(empCombo);

        // Fill employee list from DB
        fillEmployeeList();

        showBtn = new JButton("Show Items");
        showBtn.setBounds(400, 70, 120, 25);
        showBtn.setBackground(new Color(100, 149, 237));
        showBtn.setForeground(Color.WHITE);
        showBtn.setFocusPainted(false);
        showBtn.addActionListener(this);
        add(showBtn);

        // Table setup
        model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{"Emp ID", "Dept Name", "Item Name", "Quantity", "Issue Date"});
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(50, 120, 680, 300);
        add(scroll);

        setVisible(true);
    }

    private void fillEmployeeList() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");

            String sql = "SELECT emp_name FROM employee";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                empCombo.addItem(rs.getString("emp_name"));
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == showBtn) {
            String selectedEmp = empCombo.getSelectedItem().toString();
            fetchIssuedItems(selectedEmp);
        }
    }

    private void fetchIssuedItems(String empName) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");

            String sql = "SELECT e.emp_id, d.dept_name, i.item_name, iss.qty, iss.issue_date " +
                    "FROM employee e " +
                    "JOIN department d ON e.dept_id = d.dept_id " +
                    "LEFT JOIN issue iss ON e.emp_id = iss.emp_id " +
                    "LEFT JOIN item i ON i.item_id = iss.item_id " +
                    "WHERE e.emp_name = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, empName);
            ResultSet rs = ps.executeQuery();

            // Clear previous rows
            model.setRowCount(0);

            boolean hasData = false;

            while (rs.next()) {
                int empId = rs.getInt("emp_id");
                String deptName = rs.getString("dept_name");
                String itemName = rs.getString("item_name");
                int qty = rs.getInt("qty");
                Date issueDate = rs.getDate("issue_date");

                if (itemName != null) { // Only add rows where item was issued
                    hasData = true;
                    model.addRow(new Object[]{empId, deptName, itemName, qty, issueDate});
                }
            }

            if (!hasData) {
                JOptionPane.showMessageDialog(this, "This employee has not issued any items yet!");
            }

            conn.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new EmployeeTracker();
    }
}
