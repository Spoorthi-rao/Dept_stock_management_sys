import javax.swing.*;

public class IssueItem extends JFrame {

    public IssueItem() {
        setTitle("Issue Items");
        setSize(600, 400);
        setLocation(300, 200);
        setLayout(null);

        JLabel lbl = new JLabel("Issue Items Page");
        lbl.setBounds(220, 150, 300, 40);
        add(lbl);

        setVisible(true);
    }
}
