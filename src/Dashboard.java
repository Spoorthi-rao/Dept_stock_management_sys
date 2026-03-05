import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    public Dashboard() {

        setTitle("Department Stock Management System");
        setSize(1120, 630);
        setLocation(250, 100);
        setLayout(null);

        JLabel heading = new JLabel("Department Stock Management System");
        heading.setBounds(300, 30, 600, 40);
        heading.setFont(new Font("Raleway", Font.BOLD, 25));
        add(heading);

        JButton deptBtn = new JButton("Manage Departments");
        deptBtn.setBounds(150, 150, 200, 40);
        deptBtn.addActionListener(e -> new DepartmentPage());
        add(deptBtn);

        JButton empBtn = new JButton("Manage Employees");
        empBtn.setBounds(450, 150, 200, 40);
        empBtn.addActionListener(e -> new EmployeePage());
        add(empBtn);

        JButton itemBtn = new JButton("Manage Items");
        itemBtn.setBounds(750, 150, 200, 40);
        itemBtn.addActionListener(e -> new ItemPage ());
        add(itemBtn);

        JButton issueBtn = new JButton("Issue Items");
        issueBtn.setBounds(150, 250, 200, 40);
        issueBtn.addActionListener(e -> new IssuePage ());
        add(issueBtn);

        JButton purchaseBtn = new JButton("Purchase Items");
        purchaseBtn.setBounds(450, 250, 200, 40);
        purchaseBtn.addActionListener(e -> new PurchasePage());
        add(purchaseBtn);

        JButton reportBtn = new JButton("View Reports");
        reportBtn.setBounds(750, 250, 200, 40);
        reportBtn.addActionListener(e -> new ReportPage());
        add(reportBtn);
        
        JButton trackEmpBtn = new JButton("Track Employee Items");
        trackEmpBtn.setBounds(450, 350, 200, 40);
        trackEmpBtn.addActionListener(e -> new EmployeeTracker());
        add(trackEmpBtn);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(450, 420, 200, 40);
        logoutBtn.setBackground(new Color(220, 20, 60));
        logoutBtn.setForeground(Color.white);
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
        setVisible(false); // hide dashboard
        new Login();       // open login page
    }
        });
        add(logoutBtn);


        setVisible(true);
    }

    public static void main(String[] args) {
        new Dashboard();
    }
}
