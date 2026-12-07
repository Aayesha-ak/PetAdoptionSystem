package ui;

import exceptions.InvalidLoginException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import model.User;
import service.AuthService;

/**
 * UserRegistrationPanel allows new users to register an account with:
 * User ID, Name, Username, Password, and Contact Number.
 */
public class UserRegistrationPanel extends JPanel {

    private final AuthService authService;
    private final Runnable onBackToLogin;

    private JTextField userIdField;
    private JTextField nameField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField contactField;

    public UserRegistrationPanel(AuthService authService, Runnable onBackToLogin) {
        this.authService = authService;
        this.onBackToLogin = onBackToLogin;

        setLayout(new BorderLayout());
        add(createHeaderBanner(), BorderLayout.NORTH);
        add(createRegistrationCard(), BorderLayout.CENTER);
    }

    private JPanel createHeaderBanner() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(44, 62, 80));
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel titleLabel = new JLabel("Pet Adoption Processing System", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

        header.add(titleLabel, BorderLayout.CENTER);
        return header;
    }

    private JPanel createRegistrationCard() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(new Color(245, 247, 250));

        JPanel card = new JPanel(new BorderLayout(10, 12));
        card.setPreferredSize(new Dimension(460, 350));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("User Account Registration"),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JPanel fieldsPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        userIdField = new JTextField();
        nameField = new JTextField();
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        contactField = new JTextField();

        fieldsPanel.add(new JLabel("User ID:"));
        fieldsPanel.add(userIdField);
        fieldsPanel.add(new JLabel("Full Name:"));
        fieldsPanel.add(nameField);
        fieldsPanel.add(new JLabel("Username:"));
        fieldsPanel.add(usernameField);
        fieldsPanel.add(new JLabel("Password:"));
        fieldsPanel.add(passwordField);
        fieldsPanel.add(new JLabel("Contact Number:"));
        fieldsPanel.add(contactField);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        JButton backButton = new JButton("Back to Login");
        JButton clearButton = new JButton("Clear");
        JButton registerButton = new JButton("Register Account");

        backButton.addActionListener(e -> onBackToLogin.run());
        clearButton.addActionListener(e -> resetForm());
        registerButton.addActionListener(e -> handleRegister());

        buttonsPanel.add(backButton);
        buttonsPanel.add(clearButton);
        buttonsPanel.add(registerButton);

        card.add(fieldsPanel, BorderLayout.CENTER);
        card.add(buttonsPanel, BorderLayout.SOUTH);
        wrapper.add(card);
        return wrapper;
    }

    private void handleRegister() {
        String userId = userIdField.getText();
        String name = nameField.getText();
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String contact = contactField.getText();

        try {
            User registered = authService.registerUser(userId, name, username, password, contact);
            JOptionPane.showMessageDialog(
                    this,
                    "Account registered successfully!\nUser ID: " + registered.getUserId()
                            + "\nUsername: " + registered.getUsername()
                            + "\nYou can now log in as User.",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
            resetForm();
            onBackToLogin.run();
        } catch (InvalidLoginException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Registration Error",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    /**
     * Clears fields and fills in the next suggested User ID.
     */
    public void resetForm() {
        userIdField.setText(authService.suggestNextUserId());
        nameField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        contactField.setText("");
        nameField.requestFocus();
    }
}
