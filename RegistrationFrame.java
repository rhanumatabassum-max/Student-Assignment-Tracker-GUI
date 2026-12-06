
import javax.swing.*;
import java.awt.*;

public class RegistrationFrame extends JFrame {

    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JPasswordField passwordField;

    private UserManager userManager;

    public RegistrationFrame() {

        userManager = new UserManager();

        setTitle("Student Assignment Tracker - Registration");
        setSize(450, 430);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255));

        JLabel heading = new JLabel("CREATE NEW ACCOUNT");
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        heading.setBounds(90, 25, 300, 30);
        panel.add(heading);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(50, 85, 120, 25);
        panel.add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(180, 85, 200, 25);
        panel.add(nameField);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(50, 130, 120, 25);
        panel.add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(180, 130, 200, 25);
        panel.add(emailField);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setBounds(50, 175, 120, 25);
        panel.add(phoneLabel);

        phoneField = new JTextField();
        phoneField.setBounds(180, 175, 200, 25);
        panel.add(phoneField);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(50, 220, 120, 25);
        panel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(180, 220, 200, 25);
        panel.add(passwordField);

        JButton registerButton = new JButton("Register");
        registerButton.setBounds(150, 275, 130, 35);
        panel.add(registerButton);

        JButton backButton = new JButton("Back");
        backButton.setBounds(150, 325, 130, 30);
        panel.add(backButton);

        registerButton.addActionListener(e -> register());

        backButton.addActionListener(e -> dispose());

        add(panel);
        setVisible(true);
    }
    private void register() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (name.isEmpty() || email.isEmpty()
                || phone.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please fill in all fields!"
            );
            return;
        }

        boolean success = userManager.register(
            name, email, phone, password
        );

        if (success) {

            JOptionPane.showMessageDialog(
                this,
                "Registration Successful!"
            );

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Registration Failed! Check your information."
            );
        }
    }
}

