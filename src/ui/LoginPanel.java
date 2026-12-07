package ui;

import exceptions.InvalidLoginException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import model.UserAccount;
import service.AuthService;

/**
 * LoginPanel provides the initial Swing login screen for both Admin and User roles.
 * All credential validation is delegated to AuthService.
 */
public class LoginPanel extends JPanel {

    private final AuthService authService;
    private final Consumer<UserAccount> onLoginSuccess;
    private final Runnable onOpenRegister;

    private JComboBox<String> roleComboBox;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerUserButton;

    public LoginPanel(AuthService authService,
            Consumer<UserAccount> onLoginSuccess,
            Runnable onOpenRegister) {
        this.authService = authService;
        this.onLoginSuccess = onLoginSuccess;
        this.onOpenRegister = onOpenRegister;

        setLayout(new BorderLayout());
        add(createHeaderBanner(), BorderLayout.NORTH);
        add(createCenteredLoginCard(), BorderLayout.CENTER);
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

    private JPanel createCenteredLoginCard() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(new Color(245, 247, 250));

        JPanel card = new JPanel(new BorderLayout(10, 12));
        card.setPreferredSize(new Dimension(420, 290));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Login"),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JPanel fieldsPanel = new JPanel(new GridLayout(3, 2, 10, 12));
        roleComboBox = new JComboBox<>(new String[] { "Admin", "User" });
        usernameField = new JTextField();
        passwordField = new JPasswordField();

        // Allow pressing Enter inside password field to trigger login
        passwordField.addActionListener(e -> handleLogin());

        fieldsPanel.add(new JLabel("Role:"));
        fieldsPanel.add(roleComboBox);
        fieldsPanel.add(new JLabel("Username:"));
        fieldsPanel.add(usernameField);
        fieldsPanel.add(new JLabel("Password:"));
        fieldsPanel.add(passwordField);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        registerUserButton = new JButton("Register as User");
        loginButton = new JButton("Login");

        registerUserButton.addActionListener(e -> onOpenRegister.run());
        loginButton.addActionListener(e -> handleLogin());

        buttonsPanel.add(registerUserButton);
        buttonsPanel.add(loginButton);

        JLabel hintLabel = new JLabel(
                "Test Admin Login -> Username: admin  |  Password: admin123",
                SwingConstants.CENTER
        );
        hintLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hintLabel.setForeground(new Color(90, 100, 110));

        JPanel southPanel = new JPanel(new BorderLayout(0, 8));
        southPanel.add(buttonsPanel, BorderLayout.NORTH);
        southPanel.add(hintLabel, BorderLayout.SOUTH);

        card.add(fieldsPanel, BorderLayout.CENTER);
        card.add(southPanel, BorderLayout.SOUTH);
        wrapper.add(card);
        return wrapper;
    }

    /**
     * Validates credentials through AuthService and navigates to the role's dashboard.
     */
    private void handleLogin() {
        String role = (String) roleComboBox.getSelectedItem();
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            UserAccount account = authService.login(username, password, role);
            clearFields();
            onLoginSuccess.accept(account);
        } catch (InvalidLoginException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );
            passwordField.setText("");
            passwordField.requestFocus();
        }
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        roleComboBox.setSelectedIndex(0);
    }
}
