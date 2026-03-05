import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReportPage extends JFrame {

    JTabbedPane tabbedPane;
    JTable purchaseTable, issueTable, stockTable;
    DefaultTableModel purchaseModel, issueModel, stockModel;

    public ReportPage() {
        setTitle("Reports");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        tabbedPane = new JTabbedPane();

        // Purchase Report
        purchaseModel = new DefaultTableModel();
        purchaseTable = new JTable(purchaseModel);
        purchaseModel.setColumnIdentifiers(new String[]{"Purchase ID", "Dept", "Item", "Qty", "Date"});
        loadPurchaseData();
        tabbedPane.add("Purchases", new JScrollPane(purchaseTable));

        // Issue Report
        issueModel = new DefaultTableModel();
        issueTable = new JTable(issueModel);
        issueModel.setColumnIdentifiers(new String[]{"Issue ID", "Employee", "Item", "Qty", "Date"});
        loadIssueData();
        tabbedPane.add("Issues", new JScrollPane(issueTable));

        // Stock Summary
        stockModel = new DefaultTableModel();
        stockTable = new JTable(stockModel);
        stockModel.setColumnIdentifiers(new String[]{"Item ID", "Item Name", "Stock Quantity", "Description"});
        loadStockData();
        tabbedPane.add("Stock Summary", new JScrollPane(stockTable));

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    private void loadPurchaseData() {
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");
            String query = "SELECT p.purchase_id, d.dept_name, i.item_name, p.qty, p.purchase_date " +
                           "FROM purchase p " +
                           "JOIN department d ON p.dept_id = d.dept_id " +
                           "JOIN item i ON p.item_id = i.item_id";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();
            purchaseModel.setRowCount(0);

            while (rs.next()) {
                purchaseModel.addRow(new Object[]{
                        rs.getInt("purchase_id"),
                        rs.getString("dept_name"),
                        rs.getString("item_name"),
                        rs.getInt("qty"),
                        rs.getDate("purchase_date")
                });
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadIssueData() {
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");
            String query = "SELECT isue.issue_id, e.emp_name, i.item_name, isue.qty, isue.issue_date " +
                           "FROM issue isue " +
                           "JOIN employee e ON isue.emp_id = e.emp_id " +
                           "JOIN item i ON isue.item_id = i.item_id";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();
            issueModel.setRowCount(0);

            while (rs.next()) {
                issueModel.addRow(new Object[]{
                        rs.getInt("issue_id"),
                        rs.getString("emp_name"),
                        rs.getString("item_name"),
                        rs.getInt("qty"),
                        rs.getDate("issue_date")
                });
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadStockData() {
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", "root", "Spoorthi@14");
            String query = "SELECT * FROM item";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();
            stockModel.setRowCount(0);

            while (rs.next()) {
                stockModel.addRow(new Object[]{
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        rs.getInt("stock_qty"),
                        rs.getString("description")
                });
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new ReportPage();
    }
}
