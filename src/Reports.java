import javax.swing.*;

public class Reports extends JFrame {

    public Reports() {
        setTitle("View Reports");
        setSize(600, 400);
        setLocation(300, 200);
        setLayout(null);

        JLabel lbl = new JLabel("Reports Page (Stock Summary, Issue History, etc.)");
        lbl.setBounds(80, 150, 500, 40);
        add(lbl);

        setVisible(true);
    }
}
