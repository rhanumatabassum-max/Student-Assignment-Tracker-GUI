
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private UserManager userManager;

    public LoginFrame() {

        userManager = new UserManager();

        setTitle("Student Assignment Tracker - Login");
        setSize(450, 430);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255));

        JLabel heading = new JLabel("STUDENT ASSIGNMENT TRACKER");
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        heading.setBounds(55, 25, 350, 30);
        panel.add(heading);

        JLabel emailLabel = new JLabel("Email or Phone:");
        emailLabel.setBounds(50, 90, 120, 25);
        panel.add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(180, 90, 200, 25);
        panel.add(emailField);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(50, 135, 120, 25);
        panel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(180, 135, 200, 25);
        panel.add(passwordField);

        JButton loginButton = new JButton("Login");
        loginButton.setBounds(150, 185, 130, 32);
        panel.add(loginButton);

        JButton registerButton = new JButton("Register");
        registerButton.setBounds(150, 225, 130, 32);
        panel.add(registerButton);

        JButton forgotButton = new JButton("Forgot Password");
        forgotButton.setBounds(130, 265, 170, 32);
        panel.add(forgotButton);

        JButton backButton = new JButton("Back");
        backButton.setBounds(150, 310, 130, 32);
        panel.add(backButton);

        loginButton.addActionListener(e -> login());

        registerButton.addActionListener(e -> {
            new RegistrationFrame();
        });

        forgotButton.addActionListener(e -> {
            new ForgotPasswordFrame();
        });

        backButton.addActionListener(e -> dispose());

        add(panel);
        setVisible(true);
    }

    private void login() {

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter email/phone and password!"
            );
            return;
        }

        User user = userManager.login(email, password);

        if (user != null) {

            JOptionPane.showMessageDialog(
                this,
                "Login Successful! Welcome " + user.getName()
            );

            dispose();
            new DashboardFrame(user);

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Invalid email/phone or password!"
            );
        }
    }
}
