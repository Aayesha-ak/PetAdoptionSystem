package ui;

import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import model.Admin;
import model.User;
import model.UserAccount;
import service.AdoptionService;
import service.AuthService;
import service.PetService;

/**
 * MainFrame is the single Swing JFrame desktop window for the
 * Pet Adoption Processing System.
 *
 * It coordinates role-based navigation between:
 * - Login screen
 * - User registration screen
 * - Admin Dashboard (for Admin role)
 * - User Dashboard (for User role)
 */
public class MainFrame extends JFrame {

    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_REGISTER = "REGISTER";
    private static final String CARD_ADMIN_DASHBOARD = "ADMIN_DASHBOARD";
    private static final String CARD_USER_DASHBOARD = "USER_DASHBOARD";

    // Shared services across the single desktop application
    private final PetService petService;
    private final AuthService authService;
    private final AdoptionService adoptionService;

    private final CardLayout rootCardLayout;
    private final JPanel rootPanel;

    private LoginPanel loginPanel;
    private UserRegistrationPanel userRegistrationPanel;
    private AdminDashboardPanel adminDashboardPanel;
    private UserDashboardPanel userDashboardPanel;

    private UserAccount currentAccount;

    public MainFrame() {
        this.petService = new PetService();
        this.authService = new AuthService();
        this.adoptionService = new AdoptionService(petService);
        this.rootCardLayout = new CardLayout();
        this.rootPanel = new JPanel(rootCardLayout);

        setTitle("Pet Adoption Processing System");
        setSize(940, 620);
        setMinimumSize(new Dimension(800, 520));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center window on screen

        initializeScreens();
        add(rootPanel);
    }

    private void initializeScreens() {
        loginPanel = new LoginPanel(
                authService,
                this::handleLoginSuccess,
                this::openUserRegistration
        );
        userRegistrationPanel = new UserRegistrationPanel(
                authService,
                this::showLoginScreen
        );
        adminDashboardPanel = new AdminDashboardPanel(petService, adoptionService, this::handleLogout);
        userDashboardPanel = new UserDashboardPanel(petService, adoptionService, this::handleLogout);

        rootPanel.add(loginPanel, CARD_LOGIN);
        rootPanel.add(userRegistrationPanel, CARD_REGISTER);
        rootPanel.add(adminDashboardPanel, CARD_ADMIN_DASHBOARD);
        rootPanel.add(userDashboardPanel, CARD_USER_DASHBOARD);

        showLoginScreen();
    }

    private void openUserRegistration() {
        userRegistrationPanel.resetForm();
        rootCardLayout.show(rootPanel, CARD_REGISTER);
    }

    private void showLoginScreen() {
        loginPanel.clearFields();
        rootCardLayout.show(rootPanel, CARD_LOGIN);
    }

    /**
     * Routes the logged-in account strictly to its role-appropriate dashboard.
     */
    public void handleLoginSuccess(UserAccount account) {
        if (account == null) {
            return;
        }
        this.currentAccount = account;

        if (account instanceof Admin) {
            adminDashboardPanel.loadSession((Admin) account);
            rootCardLayout.show(rootPanel, CARD_ADMIN_DASHBOARD);
        } else if (account instanceof User) {
            userDashboardPanel.loadSession((User) account);
            rootCardLayout.show(rootPanel, CARD_USER_DASHBOARD);
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Unsupported account role.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );
            handleLogout();
        }
    }

    /**
     * Logs out the current user/admin and returns to the Login screen.
     */
    public void handleLogout() {
        this.currentAccount = null;
        showLoginScreen();
    }

    public UserAccount getCurrentAccount() {
        return currentAccount;
    }
}
