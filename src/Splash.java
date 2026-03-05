import javax.swing.*;
import java.awt.*;

public class Splash extends JFrame {

    Splash() {
        // ====== Title Label ======
        JLabel title = new JLabel("Department Stock Management System", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 36));
        title.setForeground(Color.black);

        // ====== Background Panel ======
        JPanel panel = new JPanel();
        panel.setBackground(new Color(173, 216, 230)); // light blue
        panel.setLayout(new BorderLayout());
        panel.add(title, BorderLayout.CENTER);

        // ====== Frame Settings ======
        add(panel);
        setUndecorated(true); // removes window border
        setSize(900, 500);
        setLocationRelativeTo(null);
        setVisible(true);

        // ====== Timer to move to Login ======
        new Thread(() -> {
            try {
                Thread.sleep(3000); // 3 seconds delay
                setVisible(false);
                new Login(); // open login page next
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Splash());
    }
}
 