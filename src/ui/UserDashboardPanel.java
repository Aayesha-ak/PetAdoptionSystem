package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import model.Animal;
import model.User;
import service.AdoptionService;
import service.PetService;

/**
 * UserDashboardPanel provides the role-specific workspace for registered Users.
 * Users can:
 * - Browse available pets, view pet details, and click "Apply for Adoption"
 * - Search available pets by species (Dog/Cat) or Pet ID and apply for adoption
 * - Track their own adoption requests (Pending, Approved, Rejected)
 * - Logout back to the login screen
 */
public class UserDashboardPanel extends JPanel {

    private static final String CARD_BROWSE = "BROWSE_AVAILABLE";
    private static final String CARD_SEARCH_SPECIES = "SEARCH_SPECIES";
    private static final String CARD_MY_REQUESTS = "MY_REQUESTS";

    private final PetService petService;
    private final AdoptionService adoptionService;
    private final Runnable onLogout;

    private User currentUser;
    private JLabel userHeaderLabel;
    private JLabel welcomeNameLabel;

    private final CardLayout cardLayout;
    private final JPanel contentPanel;

    private PetListPanel browseAvailablePanel;
    private PetSearchPanel searchAvailablePanel;
    private MyAdoptionRequestsPanel myRequestsPanel;

    public UserDashboardPanel(PetService petService, AdoptionService adoptionService, Runnable onLogout) {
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

        JLabel titleLabel = new JLabel("Pet Adoption Processing System - User Dashboard");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);

        userHeaderLabel = new JLabel("User");
        userHeaderLabel.setForeground(new Color(200, 214, 229));
        userHeaderLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> onLogout.run());

        rightPanel.add(userHeaderLabel);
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

        JPanel buttonGroup = new JPanel(new GridLayout(5, 1, 8, 10));
        buttonGroup.setOpaque(false);
        buttonGroup.setBorder(BorderFactory.createEmptyBorder(18, 12, 18, 12));

        JLabel navTitle = new JLabel("User Menu", SwingConstants.CENTER);
        navTitle.setFont(new Font("SansSerif", Font.BOLD, 14));

        JButton browseBtn = new JButton("Browse & Adopt Pets");
        JButton searchSpeciesBtn = new JButton("Search Pets by Species");
        JButton myRequestsBtn = new JButton("My Adoption Requests");
        JButton logoutBtn = new JButton("Logout");

        browseBtn.addActionListener(e -> showBrowseAvailablePets());
        searchSpeciesBtn.addActionListener(e -> showSearchBySpecies());
        myRequestsBtn.addActionListener(e -> showMyAdoptionRequests());
        logoutBtn.addActionListener(e -> onLogout.run());

        buttonGroup.add(navTitle);
        buttonGroup.add(browseBtn);
        buttonGroup.add(searchSpeciesBtn);
        buttonGroup.add(myRequestsBtn);
        buttonGroup.add(logoutBtn);

        sidebar.add(buttonGroup, BorderLayout.NORTH);
        return sidebar;
    }

    private JPanel createContentCards() {
        JPanel browseContainer = createBrowseContainer();
        searchAvailablePanel = new PetSearchPanel(petService, true, this::openAdoptionForm);
        myRequestsPanel = new MyAdoptionRequestsPanel(adoptionService);

        contentPanel.add(browseContainer, CARD_BROWSE);
        contentPanel.add(searchAvailablePanel, CARD_SEARCH_SPECIES);
        contentPanel.add(myRequestsPanel, CARD_MY_REQUESTS);

        cardLayout.show(contentPanel, CARD_BROWSE);
        return contentPanel;
    }

    private JPanel createBrowseContainer() {
        JPanel container = new JPanel(new BorderLayout(0, 8));

        JPanel welcomeBanner = new JPanel(new GridLayout(2, 1, 2, 2));
        welcomeBanner.setBackground(Color.WHITE);
        welcomeBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(210, 218, 226)),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        welcomeNameLabel = new JLabel("Welcome!");
        welcomeNameLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        welcomeNameLabel.setForeground(new Color(44, 62, 80));

        JLabel subtitle = new JLabel(
                "Select an available pet and click 'View Details' (then 'Apply for Adoption') to submit a request."
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(90, 100, 110));

        welcomeBanner.add(welcomeNameLabel);
        welcomeBanner.add(subtitle);

        browseAvailablePanel = new PetListPanel(
                petService,
                true,
                "Available Pets for Adoption",
                this::openAdoptionForm
        );

        container.add(welcomeBanner, BorderLayout.NORTH);
        container.add(browseAvailablePanel, BorderLayout.CENTER);
        return container;
    }

    /**
     * Opens the modal Adoption Request form pre-filled with the logged-in user's details.
     */
    private void openAdoptionForm(Animal selectedPet) {
        if (currentUser == null || selectedPet == null) {
            return;
        }
        Window window = SwingUtilities.getWindowAncestor(this);
        Frame owner = (window instanceof Frame) ? (Frame) window : null;

        AdoptionRequestDialog dialog = new AdoptionRequestDialog(
                owner,
                adoptionService,
                currentUser,
                selectedPet,
                () -> {
                    browseAvailablePanel.refreshList();
                    searchAvailablePanel.clearFilters();
                    myRequestsPanel.refreshRequests();
                }
        );
        dialog.setVisible(true);
    }

    public void showBrowseAvailablePets() {
        browseAvailablePanel.refreshList();
        cardLayout.show(contentPanel, CARD_BROWSE);
    }

    public void showSearchBySpecies() {
        searchAvailablePanel.clearFilters();
        cardLayout.show(contentPanel, CARD_SEARCH_SPECIES);
    }

    public void showMyAdoptionRequests() {
        myRequestsPanel.setCurrentUser(currentUser);
        cardLayout.show(contentPanel, CARD_MY_REQUESTS);
    }

    /**
     * Updates the User welcome labels, refreshes requests, and opens Browse Available Pets.
     */
    public void loadSession(User user) {
        this.currentUser = user;
        userHeaderLabel.setText("User: " + user.getName() + " (" + user.getUserId() + ")");
        welcomeNameLabel.setText("Welcome, " + user.getName() + "!");
        myRequestsPanel.setCurrentUser(user);
        showBrowseAvailablePets();
    }
}
