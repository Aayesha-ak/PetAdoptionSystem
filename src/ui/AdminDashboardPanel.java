package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import model.Admin;
import service.AdoptionService;
import service.PetService;

/**
 * AdminDashboardPanel provides the Admin workspace inside the Swing application.
 * Admin has full access to:
 * - Dashboard Overview (with Admin welcome message & live pet/request statistics)
 * - Pet Registration
 * - View All Registered Pets
 * - Pet Search
 * - Adoption Requests (Approve / Reject)
 * - Logout
 */
public class AdminDashboardPanel extends JPanel {

    private static final String CARD_OVERVIEW = "OVERVIEW";
    private static final String CARD_REGISTRATION = "REGISTRATION";
    private static final String CARD_VIEW_ALL = "VIEW_ALL";
    private static final String CARD_SEARCH = "SEARCH";
    private static final String CARD_ADOPTION_REQUESTS = "ADOPTION_REQUESTS";

    private final PetService petService;
    private final AdoptionService adoptionService;
    private final Runnable onLogout;

    private Admin currentAdmin;

    // Header & overview labels
    private JLabel adminHeaderLabel;
    private JLabel overviewWelcomeLabel;
    private JLabel totalPetsValueLabel;
    private JLabel availablePetsValueLabel;
    private JLabel adoptedPetsValueLabel;
    private JLabel pendingRequestsValueLabel;

    private final CardLayout cardLayout;
    private final JPanel contentPanel;

    private PetRegistrationPanel registrationPanel;
    private PetListPanel viewAllPetsPanel;
    private PetSearchPanel searchPanel;
    private AdminAdoptionRequestsPanel adoptionRequestsPanel;

    public AdminDashboardPanel(PetService petService, AdoptionService adoptionService, Runnable onLogout) {
        this.petService = petService;
        this.adoptionService = adoptionService;
        this.onLogout = onLogout;
        this.cardLayout = new CardLayout();
        this.contentPanel = new JPanel(cardLayout);

        setLayout(new BorderLayout());
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createNavigationPanel(), BorderLayout.WEST);
        add(createContentCards(), BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(44, 62, 80));
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel titleLabel = new JLabel("Pet Adoption Processing System - Admin Dashboard");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);

        adminHeaderLabel = new JLabel("Admin: admin");
        adminHeaderLabel.setForeground(new Color(200, 214, 229));
        adminHeaderLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> onLogout.run());

        rightPanel.add(adminHeaderLabel);
        rightPanel.add(logoutBtn);

        header.add(titleLabel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel createNavigationPanel() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(new Color(236, 240, 241));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(200, 200, 200)));

        JPanel buttonGroup = new JPanel(new GridLayout(7, 1, 8, 10));
        buttonGroup.setOpaque(false);
        buttonGroup.setBorder(BorderFactory.createEmptyBorder(18, 12, 18, 12));

        JLabel navTitle = new JLabel("Admin Menu", SwingConstants.CENTER);
        navTitle.setFont(new Font("SansSerif", Font.BOLD, 14));

        JButton overviewBtn = new JButton("Dashboard Overview");
        JButton registrationBtn = new JButton("Pet Registration");
        JButton viewAllBtn = new JButton("View All Pets");
        JButton searchBtn = new JButton("Pet Search");
        JButton adoptionRequestsBtn = new JButton("Adoption Requests");
        JButton logoutBtn = new JButton("Logout");

        overviewBtn.addActionListener(e -> showOverview());
        registrationBtn.addActionListener(e -> showRegistration());
        viewAllBtn.addActionListener(e -> showViewAllPets());
        searchBtn.addActionListener(e -> showPetSearch());
        adoptionRequestsBtn.addActionListener(e -> showAdoptionRequests());
        logoutBtn.addActionListener(e -> onLogout.run());

        buttonGroup.add(navTitle);
        buttonGroup.add(overviewBtn);
        buttonGroup.add(registrationBtn);
        buttonGroup.add(viewAllBtn);
        buttonGroup.add(searchBtn);
        buttonGroup.add(adoptionRequestsBtn);
        buttonGroup.add(logoutBtn);

        sidebar.add(buttonGroup, BorderLayout.NORTH);
        return sidebar;
    }

    private JPanel createContentCards() {
        JPanel overviewPanel = createOverviewPanel();
        registrationPanel = new PetRegistrationPanel(petService);
        viewAllPetsPanel = new PetListPanel(petService, false, "All Registered Pets");
        searchPanel = new PetSearchPanel(petService);
        adoptionRequestsPanel = new AdminAdoptionRequestsPanel(adoptionService);

        contentPanel.add(overviewPanel, CARD_OVERVIEW);
        contentPanel.add(registrationPanel, CARD_REGISTRATION);
        contentPanel.add(viewAllPetsPanel, CARD_VIEW_ALL);
        contentPanel.add(searchPanel, CARD_SEARCH);
        contentPanel.add(adoptionRequestsPanel, CARD_ADOPTION_REQUESTS);

        cardLayout.show(contentPanel, CARD_OVERVIEW);
        return contentPanel;
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Welcome section
        JPanel welcomePanel = new JPanel(new GridLayout(2, 1, 4, 4));
        welcomePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 226)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        welcomePanel.setBackground(Color.WHITE);

        overviewWelcomeLabel = new JLabel("Welcome, admin!");
        overviewWelcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        overviewWelcomeLabel.setForeground(new Color(44, 62, 80));

        JLabel roleDescLabel = new JLabel(
                "Manage pet registrations, view all registered pets, and search pets from the dashboard."
        );
        roleDescLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        roleDescLabel.setForeground(new Color(90, 100, 110));

        welcomePanel.add(overviewWelcomeLabel);
        welcomePanel.add(roleDescLabel);

        // Live summary grid
        JPanel statsGrid = new JPanel(new GridLayout(2, 2, 14, 14));
        totalPetsValueLabel = new JLabel("0", SwingConstants.CENTER);
        availablePetsValueLabel = new JLabel("0", SwingConstants.CENTER);
        adoptedPetsValueLabel = new JLabel("0", SwingConstants.CENTER);
        pendingRequestsValueLabel = new JLabel("0", SwingConstants.CENTER);

        statsGrid.add(createStatCard("Total Registered Pets", totalPetsValueLabel));
        statsGrid.add(createStatCard("Available for Adoption", availablePetsValueLabel));
        statsGrid.add(createStatCard("Adopted Pets", adoptedPetsValueLabel));
        statsGrid.add(createStatCard("Pending Adoption Requests", pendingRequestsValueLabel));

        // Quick actions bar
        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        quickActions.setBorder(BorderFactory.createTitledBorder("Quick Actions"));

        JButton quickRegisterBtn = new JButton("Register New Pet");
        JButton quickViewAllBtn = new JButton("View All Registered Pets");
        JButton quickSearchBtn = new JButton("Search Pets");
        JButton quickRequestsBtn = new JButton("Manage Adoption Requests");

        quickRegisterBtn.addActionListener(e -> showRegistration());
        quickViewAllBtn.addActionListener(e -> showViewAllPets());
        quickSearchBtn.addActionListener(e -> showPetSearch());
        quickRequestsBtn.addActionListener(e -> showAdoptionRequests());

        quickActions.add(quickRegisterBtn);
        quickActions.add(quickViewAllBtn);
        quickActions.add(quickSearchBtn);
        quickActions.add(quickRequestsBtn);

        panel.add(welcomePanel, BorderLayout.NORTH);
        panel.add(statsGrid, BorderLayout.CENTER);
        panel.add(quickActions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createStatCard(String labelText, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 226)),
                BorderFactory.createEmptyBorder(16, 14, 16, 14)
        ));

        JLabel title = new JLabel(labelText, SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 13));
        title.setForeground(new Color(80, 95, 110));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLabel.setForeground(new Color(44, 62, 80));

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void refreshOverviewStats() {
        int total = petService.getTotalPets();
        int available = petService.findPets(true).size();
        int adopted = petService.findPets(false).size();
        int pending = adoptionService.getPendingRequestsCount();

        totalPetsValueLabel.setText(String.valueOf(total));
        availablePetsValueLabel.setText(String.valueOf(available));
        adoptedPetsValueLabel.setText(String.valueOf(adopted));
        pendingRequestsValueLabel.setText(String.valueOf(pending));
    }

    public void showOverview() {
        refreshOverviewStats();
        cardLayout.show(contentPanel, CARD_OVERVIEW);
    }

    public void showRegistration() {
        registrationPanel.refreshPetTable();
        cardLayout.show(contentPanel, CARD_REGISTRATION);
    }

    public void showViewAllPets() {
        viewAllPetsPanel.refreshList();
        cardLayout.show(contentPanel, CARD_VIEW_ALL);
    }

    public void showPetSearch() {
        searchPanel.clearFilters();
        cardLayout.show(contentPanel, CARD_SEARCH);
    }

    public void showAdoptionRequests() {
        adoptionRequestsPanel.setCurrentAdmin(currentAdmin);
        cardLayout.show(contentPanel, CARD_ADOPTION_REQUESTS);
    }

    /**
     * Updates the Admin welcome labels and opens the Dashboard Overview.
     */
    public void loadSession(Admin admin) {
        this.currentAdmin = admin;
        adminHeaderLabel.setText("Admin: " + admin.getUsername() + " (" + admin.getAdminId() + ")");
        overviewWelcomeLabel.setText("Welcome, " + admin.getUsername() + "!");
        adoptionRequestsPanel.setCurrentAdmin(admin);
        showOverview();
    }
}
