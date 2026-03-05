import javax.swing.*;

public class ManageDepartment extends JFrame {

    public ManageDepartment() {
        setTitle("Manage Departments");
        setSize(600, 400);
        setLocation(300, 200);
        setLayout(null);

        JLabel lbl = new JLabel("Manage Departments Page");
        lbl.setBounds(180, 150, 300, 40);
        add(lbl);

        setVisible(true);
    }
}
