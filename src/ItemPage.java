import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ItemPage extends JFrame implements ActionListener {

    JTable itemTable;
    DefaultTableModel model;
    JTextField nameField, qtyField, descField;
    JButton addBtn, updateBtn, deleteBtn;

    public ItemPage() {
        setTitle("Item / Stock Management");
        setSize(700, 450);
        setLayout(null);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(240, 248, 255));

        JLabel heading = new JLabel("Manage Items / Stock");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setBounds(220, 10, 300, 30);
        add(heading);

        // Form Labels
        JLabel nameLabel = new JLabel("Item Name:");
        nameLabel.setBounds(20, 50, 100, 25);
        add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(120, 50, 150, 25);
        add(nameField);

        JLabel qtyLabel = new JLabel("Quantity:");
        qtyLabel.setBounds(300, 50, 100, 25);
        add(qtyLabel);

        qtyField = new JTextField();
        qtyField.setBounds(400, 50, 150, 25);
        add(qtyField);

        JLabel descLabel = new JLabel("Description:");
        descLabel.setBounds(20, 90, 100, 25);
        add(descLabel);

        descField = new JTextField();
        descField.setBounds(120, 90, 430, 25);
        add(descField);

        addBtn = new JButton("Add");
        addBtn.setBounds(600, 50, 70, 25);
        addBtn.addActionListener(this);
        add(addBtn);

        updateBtn = new JButton("Update");
        updateBtn.setBounds(600, 90, 70, 25);
        updateBtn.addActionListener(this);
        add(updateBtn);

        deleteBtn = new JButton("Delete");
        deleteBtn.setBounds(600, 130, 70, 25);
        deleteBtn.addActionListener(this);
        add(deleteBtn);

        // Table
        model = new DefaultTableModel();
        itemTable = new JTable(model);
        model.addColumn("Item ID");
        model.addColumn("Item Name");
        model.addColumn("Quantity");
        model.addColumn("Description");

        JScrollPane scroll = new JScrollPane(itemTable);
        scroll.setBounds(20, 170, 650, 220);
        add(scroll);

        loadItems();

        itemTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = itemTable.getSelectedRow();
                nameField.setText(model.getValueAt(row, 1).toString());
                qtyField.setText(model.getValueAt(row, 2).toString());
                descField.setText(model.getValueAt(row, 3).toString());
            }
        });

        setVisible(true);
    }

    private void loadItems() {
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM item");

            model.setRowCount(0); // clear table
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        rs.getInt("stock_qty"),
                        rs.getString("description")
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
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");

            String name = nameField.getText();
            int qty = qtyField.getText().isEmpty() ? 0 : Integer.parseInt(qtyField.getText());
            String desc = descField.getText();

            int row = itemTable.getSelectedRow();

            if (e.getSource() == addBtn) {
                if (!name.isEmpty()) {
                    PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO item(item_name, stock_qty, description) VALUES(?,?,?)");
                    ps.setString(1, name);
                    ps.setInt(2, qty);
                    ps.setString(3, desc);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Item Added!");
                    nameField.setText("");
                    qtyField.setText("");
                    descField.setText("");
                    loadItems();
                }

            } else if (e.getSource() == updateBtn) {
                if (row >= 0) {
                    int item_id = (int) model.getValueAt(row, 0);
                    PreparedStatement ps = conn.prepareStatement(
                            "UPDATE item SET item_name=?, stock_qty=?, description=? WHERE item_id=?");
                    ps.setString(1, name);
                    ps.setInt(2, qty);
                    ps.setString(3, desc);
                    ps.setInt(4, item_id);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Item Updated!");
                    nameField.setText("");
                    qtyField.setText("");
                    descField.setText("");
                    loadItems();
                }

            } else if (e.getSource() == deleteBtn) {
                if (row >= 0) {
                    int item_id = (int) model.getValueAt(row, 0);
                    int confirm = JOptionPane.showConfirmDialog(this, "Are you sure?", "Delete", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        PreparedStatement ps = conn.prepareStatement("DELETE FROM item WHERE item_id=?");
                        ps.setInt(1, item_id);
                        ps.executeUpdate();
                        JOptionPane.showMessageDialog(this, "Item Deleted!");
                        nameField.setText("");
                        qtyField.setText("");
                        descField.setText("");
                        loadItems();
                    }
                }
            }

            conn.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new ItemPage();
    }
}
