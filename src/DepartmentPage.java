import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class DepartmentPage extends JFrame {

    JTable deptTable;
    DefaultTableModel model;
    JTextField deptField;
    JButton addBtn, updateBtn, deleteBtn, refreshBtn, backBtn;

    public DepartmentPage() {
        setTitle("Department Management");
        setSize(700, 500);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel title = new JLabel("Department Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBounds(200, 10, 300, 30);
        add(title);

        // Table
        model = new DefaultTableModel();
        model.addColumn("Department ID");
        model.addColumn("Department Name");

        deptTable = new JTable(model);
        JScrollPane scroll = new JScrollPane(deptTable);
        scroll.setBounds(50, 60, 580, 250);
        add(scroll);

        // Form
        JLabel deptLabel = new JLabel("Department Name:");
        deptLabel.setBounds(50, 330, 150, 25);
        add(deptLabel);

        deptField = new JTextField();
        deptField.setBounds(180, 330, 200, 25);
        add(deptField);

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
        backBtn.setBounds(250, 410, 180, 30);
        add(backBtn);

        // Load table data
        loadTable();

        // Button Actions
        addBtn.addActionListener(e -> addDepartment());
        updateBtn.addActionListener(e -> updateDepartment());
        deleteBtn.addActionListener(e -> deleteDepartment());
        refreshBtn.addActionListener(e -> loadTable());
        backBtn.addActionListener(e -> {
            dispose();
            new Dashboard(); // go back to dashboard
        });

        // Row click
        deptTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int selected = deptTable.getSelectedRow();
                if (selected >= 0) {
                    deptField.setText(model.getValueAt(selected, 1).toString());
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
                "Spoorthi@14" // <-- change if your DB password is different
        );
    }

    private void loadTable() {
        model.setRowCount(0); // clear table
        try (Connection conn = getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM department");
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt("dept_id"), rs.getString("dept_name")});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading departments: " + e.getMessage());
        }
    }

    private void addDepartment() {
        String name = deptField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter department name!");
            return;
        }
        try (Connection conn = getConnection()) {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO department (dept_name) VALUES (?)");
            ps.setString(1, name);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Department added successfully!");
            deptField.setText("");
            loadTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding department: " + e.getMessage());
        }
    }

    private void updateDepartment() {
        int selected = deptTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select a department to update!");
            return;
        }
        int id = (int) model.getValueAt(selected, 0);
        String name = deptField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter department name!");
            return;
        }
        try (Connection conn = getConnection()) {
            PreparedStatement ps = conn.prepareStatement("UPDATE department SET dept_name=? WHERE dept_id=?");
            ps.setString(1, name);
            ps.setInt(2, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Department updated successfully!");
            deptField.setText("");
            loadTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating department: " + e.getMessage());
        }
    }

    private void deleteDepartment() {
        int selected = deptTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select a department to delete!");
            return;
        }
        int id = (int) model.getValueAt(selected, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this department?");
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = getConnection()) {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM department WHERE dept_id=?");
                ps.setInt(1, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Department deleted successfully!");
                deptField.setText("");
                loadTable();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting department: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        new DepartmentPage();
    }
}
