import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class PurchasePage extends JFrame implements ActionListener {

    JComboBox<String> deptCombo, itemCombo;
    JTextField qtyField, dateField;
    JButton addBtn;
    DefaultComboBoxModel<String> deptModel, itemModel;

    public PurchasePage() {
        setTitle("Purchase Entry");
        setSize(600, 350);
        setLayout(null);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(240, 248, 255));

        JLabel heading = new JLabel("Record Purchase");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setBounds(200, 10, 300, 30);
        add(heading);

        // Department
        JLabel deptLabel = new JLabel("Department:");
        deptLabel.setBounds(50, 60, 100, 25);
        add(deptLabel);

        deptModel = new DefaultComboBoxModel<>();
        deptCombo = new JComboBox<>(deptModel);
        deptCombo.setBounds(160, 60, 180, 25);
        add(deptCombo);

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

        // Add Button
        addBtn = new JButton("Add Purchase");
        addBtn.setBounds(200, 230, 150, 30);
        addBtn.addActionListener(this);
        add(addBtn);

        loadDepartments();
        loadItems();

        setVisible(true);
    }

    private void loadDepartments() {
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT dept_id, dept_name FROM department");

            deptModel.removeAllElements();
            while (rs.next()) {
                deptModel.addElement(rs.getInt("dept_id") + " - " + rs.getString("dept_name"));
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
            ResultSet rs = stmt.executeQuery("SELECT item_id, item_name FROM item");

            itemModel.removeAllElements();
            while (rs.next()) {
                itemModel.addElement(rs.getInt("item_id") + " - " + rs.getString("item_name"));
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) {
            try {
                int dept_id = Integer.parseInt(deptCombo.getSelectedItem().toString().split(" - ")[0]);
                int item_id = Integer.parseInt(itemCombo.getSelectedItem().toString().split(" - ")[0]);
                int qty = Integer.parseInt(qtyField.getText());
                String date = dateField.getText();

                Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");

                // 1️⃣ Insert into purchase table
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO purchase(dept_id, item_id, qty, purchase_date) VALUES(?,?,?,?)");
                ps.setInt(1, dept_id);
                ps.setInt(2, item_id);
                ps.setInt(3, qty);
                ps.setString(4, date);
                ps.executeUpdate();

                // 2️⃣ Update item stock quantity
                PreparedStatement ps2 = conn.prepareStatement(
                        "UPDATE item SET stock_qty = stock_qty + ? WHERE item_id = ?");
                ps2.setInt(1, qty);
                ps2.setInt(2, item_id);
                ps2.executeUpdate();

                conn.close();

                JOptionPane.showMessageDialog(this, "Purchase Recorded & Stock Updated!");
                qtyField.setText("");

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        new PurchasePage();
    }
}
