import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Login extends JFrame implements ActionListener {

    JTextField userField;
    JPasswordField passField;
    JButton loginBtn, clearBtn;
    JCheckBox showPass;

    Login() {
        setTitle("Department Stock Management System - Login");
        setSize(450, 300);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(240, 248, 255));

        JLabel title = new JLabel("Login to Continue");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBounds(140, 20, 200, 30);
        add(title);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setBounds(80, 80, 100, 25);
        add(userLabel);

        userField = new JTextField();
        userField.setBounds(180, 80, 170, 25);
        add(userField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passLabel.setBounds(80, 120, 100, 25);
        add(passLabel);

        passField = new JPasswordField();
        passField.setBounds(180, 120, 170, 25);
        add(passField);

        showPass = new JCheckBox("Show Password");
        showPass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPass.setBackground(new Color(240, 248, 255));
        showPass.setBounds(180, 150, 150, 20);
        showPass.addActionListener(e -> {
            passField.setEchoChar(showPass.isSelected() ? (char) 0 : '•');
        });
        add(showPass);

        loginBtn = new JButton("Login");
        loginBtn.setBounds(130, 200, 80, 30);
        loginBtn.setBackground(new Color(100, 149, 237));
        loginBtn.setForeground(Color.white);
        loginBtn.setFocusPainted(false);
        loginBtn.addActionListener(this);
        add(loginBtn);

        clearBtn = new JButton("Clear");
        clearBtn.setBounds(230, 200, 80, 30);
        clearBtn.setBackground(new Color(220, 20, 60));
        clearBtn.setForeground(Color.white);
        clearBtn.setFocusPainted(false);
        clearBtn.addActionListener(this);
        add(clearBtn);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginBtn) {
            String user = userField.getText();
            String pass = new String(passField.getPassword());

            try {
                // 1️⃣ Load MySQL Driver
                Class.forName("com.mysql.cj.jdbc.Driver");

                // 2️⃣ Connect to Database (update name, username, password)
                Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/dept_stock", // <-- your DB name
                    "root",                                   // <-- your MySQL username
                    "Spoorthi@14"                    // <-- your MySQL password
                );

                // 3️⃣ Prepare Query
                String query = "SELECT * FROM users WHERE username=? AND password=?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, user);
                stmt.setString(2, pass);

                // 4️⃣ Execute Query
                ResultSet rs = stmt.executeQuery();

                // 5️⃣ Validate
                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Login Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    setVisible(false);
                    new Dashboard(); // open next screen
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid username or password!", "Error", JOptionPane.ERROR_MESSAGE);
                }

                conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == clearBtn) {
            userField.setText("");
            passField.setText("");
        }
    }

    public static void main(String[] args) {
        new Login();
    }
}
