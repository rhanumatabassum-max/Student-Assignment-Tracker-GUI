
import javax.swing.*;
import java.awt.*;

public class ForgotPasswordFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField newPasswordField;

    private UserManager userManager;

    public ForgotPasswordFrame() {

        userManager = new UserManager();

        setTitle("Student Assignment Tracker - Forgot Password");
        setSize(450, 330);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255));

        JLabel heading = new JLabel("RESET YOUR PASSWORD");
        heading.setFont(new Font("Arial", Font.BOLD, 19));
        heading.setBounds(85, 30, 300, 30);
        panel.add(heading);

        JLabel emailLabel = new JLabel("Email or Phone:");
        emailLabel.setBounds(45, 100, 125, 25);
        panel.add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(175, 100, 200, 25);
        panel.add(emailField);

        JLabel passwordLabel = new JLabel("New Password:");
        passwordLabel.setBounds(45, 150, 125, 25);
        panel.add(passwordLabel);

        newPasswordField = new JPasswordField();
        newPasswordField.setBounds(175, 150, 200, 25);
        panel.add(newPasswordField);

        JButton resetButton = new JButton("Reset Password");
        resetButton.setBounds(130, 205, 160, 35);
        panel.add(resetButton);

        JButton backButton = new JButton("Back");
        backButton.setBounds(150, 250, 120, 30);
        panel.add(backButton);

        resetButton.addActionListener(e -> resetPassword());

        backButton.addActionListener(e -> dispose());

        add(panel);
        setVisible(true);
    }

    private void resetPassword() {

        String emailOrPhone = emailField.getText().trim();
        String newPassword = new String(
            newPasswordField.getPassword()
        );

        if (emailOrPhone.isEmpty() || newPassword.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please fill in all fields!"
            );
            return;
        }

        boolean success = userManager.forgotPassword(
            emailOrPhone,
            newPassword
        );

        if (success) {

            JOptionPane.showMessageDialog(
                this,
                "Password Reset Successful!"
            );

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Password Reset Failed! Check your information and password."
            );
        }
    }
}
