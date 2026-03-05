import javax.swing.*;

public class PurchaseItem extends JFrame {

    public PurchaseItem() {
        setTitle("Purchase Items");
        setSize(600, 400);
        setLocation(300, 200);
        setLayout(null);

        JLabel lbl = new JLabel("Purchase Items Page");
        lbl.setBounds(210, 150, 300, 40);
        add(lbl);

        setVisible(true);
    }
}
