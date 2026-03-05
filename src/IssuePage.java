import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class IssuePage extends JFrame implements ActionListener {

    JComboBox<String> empCombo, itemCombo;
    JTextField qtyField, dateField;
    JButton issueBtn;
    DefaultComboBoxModel<String> empModel, itemModel;

    public IssuePage() {
        setTitle("Issue Items");
        setSize(600, 350);
        setLayout(null);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(240, 248, 255));

        JLabel heading = new JLabel("Issue Item to Employee");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setBounds(160, 10, 300, 30);
        add(heading);

        // Employee
        JLabel empLabel = new JLabel("Employee:");
        empLabel.setBounds(50, 60, 100, 25);
        add(empLabel);

        empModel = new DefaultComboBoxModel<>();
        empCombo = new JComboBox<>(empModel);
        empCombo.setBounds(160, 60, 180, 25);
        add(empCombo);

        // Item
        JLabel itemLabel = new JLabel("Item:");
        itemLabel.setBounds(50, 100, 100, 25);
        add(itemLabel);

        itemModel = new DefaultComboBoxModel<>();
        itemCombo = new JComboBox<>(itemModel);
        itemCombo.setBounds(160, 100, 180, 25);
        add(itemCombo);

        // Quantity
        JLabel qtyLabel = new JLabel("Quantity:");
        qtyLabel.setBounds(50, 140, 100, 25);
        add(qtyLabel);

        qtyField = new JTextField();
        qtyField.setBounds(160, 140, 180, 25);
        add(qtyField);

        // Date
        JLabel dateLabel = new JLabel("Date (YYYY-MM-DD):");
        dateLabel.setBounds(50, 180, 150, 25);
        add(dateLabel);

        dateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        dateField.setBounds(200, 180, 140, 25);
        add(dateField);

        // Issue Button
        issueBtn = new JButton("Issue Item");
        issueBtn.setBounds(200, 230, 150, 30);
        issueBtn.addActionListener(this);
        add(issueBtn);

        loadEmployees();
        loadItems();

        setVisible(true);
    }

    private void loadEmployees() {
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT emp_id, emp_name FROM employee");

            empModel.removeAllElements();
            while (rs.next()) {
                empModel.addElement(rs.getInt("emp_id") + " - " + rs.getString("emp_name"));
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadItems() {
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT item_id, item_name, stock_qty FROM item");

            itemModel.removeAllElements();
            while (rs.next()) {
                itemModel.addElement(rs.getInt("item_id") + " - " + rs.getString("item_name") + 
                                     " (Stock: " + rs.getInt("stock_qty") + ")");
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == issueBtn) {
            try {
                int emp_id = Integer.parseInt(empCombo.getSelectedItem().toString().split(" - ")[0]);
                String[] itemParts = itemCombo.getSelectedItem().toString().split(" - ");
                int item_id = Integer.parseInt(itemParts[0]);
                int qty = Integer.parseInt(qtyField.getText());
                String date = dateField.getText();

                Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");

                // 1️⃣ Check current stock
                PreparedStatement psCheck = conn.prepareStatement(
                        "SELECT stock_qty FROM item WHERE item_id=?");
                psCheck.setInt(1, item_id);
                ResultSet rs = psCheck.executeQuery();
                rs.next();
                int stock = rs.getInt("stock_qty");

                if (qty > stock) {
                    JOptionPane.showMessageDialog(this, "Error: Quantity exceeds stock (" + stock + ")");
                    conn.close();
                    return;
                }

                // 2️⃣ Insert into issue table
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO issue(emp_id, item_id, qty, issue_date) VALUES(?,?,?,?)");
                ps.setInt(1, emp_id);
                ps.setInt(2, item_id);
                ps.setInt(3, qty);
                ps.setString(4, date);
                ps.executeUpdate();

                // 3️⃣ Update stock
                PreparedStatement psUpdate = conn.prepareStatement(
                        "UPDATE item SET stock_qty = stock_qty - ? WHERE item_id = ?");
                psUpdate.setInt(1, qty);
                psUpdate.setInt(2, item_id);
                psUpdate.executeUpdate();

                conn.close();

                JOptionPane.showMessageDialog(this, "Item Issued Successfully!");
                qtyField.setText("");
                loadItems(); // refresh stock display

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        new IssuePage();
    }
}
