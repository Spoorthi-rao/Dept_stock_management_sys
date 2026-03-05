import javax.swing.*;

public class ManageItem extends JFrame {

    public ManageItem() {
        setTitle("Manage Items");
        setSize(600, 400);
        setLocation(300, 200);
        setLayout(null);

        JLabel lbl = new JLabel("Manage Items Page");
        lbl.setBounds(200, 150, 300, 40);
        add(lbl);

        setVisible(true);
    }
}
