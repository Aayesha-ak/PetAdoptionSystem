package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Animal;
import service.PetService;

/**
 * PetSearchPanel provides the Swing GUI for Module 2: Pet Search.
 * Supports two modes:
 * - Admin mode (availableOnlyMode = false): search All / Available / Adopted pets.
 * - User mode  (availableOnlyMode = true):  view and search only Available pets.
 */
public class PetSearchPanel extends JPanel {

    private final PetService petService;
    private final boolean availableOnlyMode;
    private final Consumer<Animal> onApplyForAdoption;

    // Search & filter controls
    private JTextField petIdField;
    private JComboBox<String> speciesComboBox;
    private JComboBox<String> adoptionStatusComboBox;
    private JButton searchButton;
    private JButton clearFiltersButton;
    private JButton viewDetailsButton;

    // Results table
    private DefaultTableModel tableModel;
    private JTable resultsTable;
    private JLabel statusMessageLabel;

    /**
     * Default constructor (Admin mode: all adoption statuses allowed).
     */
    public PetSearchPanel(PetService petService) {
        this(petService, false, null);
    }

    /**
     * Overloaded constructor allowing User mode to restrict results to Available pets only.
     */
    public PetSearchPanel(PetService petService, boolean availableOnlyMode) {
        this(petService, availableOnlyMode, null);
    }

    /**
     * Overloaded constructor with optional "Apply for Adoption" callback for User mode.
     */
    public PetSearchPanel(PetService petService, boolean availableOnlyMode,
            Consumer<Animal> onApplyForAdoption) {
        this.petService = petService;
        this.availableOnlyMode = availableOnlyMode;
        this.onApplyForAdoption = onApplyForAdoption;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createSearchFormPanel(), BorderLayout.NORTH);
        add(createResultsTablePanel(), BorderLayout.CENTER);
        add(createFooterPanel(), BorderLayout.SOUTH);

        clearFilters();
    }

    /**
     * Builds the search form with Pet ID field, Species dropdown,
     * Adoption Status dropdown, Search button, and Clear Filters button.
     */
    private JPanel createSearchFormPanel() {
        JPanel container = new JPanel(new BorderLayout(8, 8));
        container.setBorder(BorderFactory.createTitledBorder("Search & Filter Pets"));

        JPanel fieldsPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        fieldsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        petIdField = new JTextField();
        speciesComboBox = new JComboBox<>(new String[] { "All", "Dog", "Cat" });
        if (availableOnlyMode) {
            adoptionStatusComboBox = new JComboBox<>(new String[] { "Available" });
            adoptionStatusComboBox.setEnabled(false);
        } else {
            adoptionStatusComboBox = new JComboBox<>(new String[] { "All", "Available", "Adopted" });
        }

        // Allow pressing Enter inside the Pet ID field to trigger search
        petIdField.addActionListener(e -> handleSearch());

        fieldsPanel.add(new JLabel("Pet ID (optional, e.g., PET-101):"));
        fieldsPanel.add(petIdField);

        fieldsPanel.add(new JLabel("Species:"));
        fieldsPanel.add(speciesComboBox);

        fieldsPanel.add(new JLabel("Adoption Status:"));
        fieldsPanel.add(adoptionStatusComboBox);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        clearFiltersButton = new JButton("Clear Filters");
        searchButton = new JButton("Search");

        clearFiltersButton.addActionListener(e -> clearFilters());
        searchButton.addActionListener(e -> handleSearch());

        buttonPanel.add(clearFiltersButton);
        buttonPanel.add(searchButton);

        container.add(fieldsPanel, BorderLayout.CENTER);
        container.add(buttonPanel, BorderLayout.SOUTH);
        return container;
    }

    /**
     * Builds the JTable inside a JScrollPane to display matching pets.
     */
    private JPanel createResultsTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Matching Pets"));

        String[] columns = {
            "Pet ID",
            "Name",
            "Species",
            "Gender",
            "Age",
            "Vaccination Status",
            "Adoption Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultsTable = new JTable(tableModel);
        resultsTable.setRowHeight(24);
        resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        resultsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && resultsTable.getSelectedRow() >= 0) {
                    handleViewDetails();
                }
            }
        });

        panel.add(new JScrollPane(resultsTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        statusMessageLabel = new JLabel("Showing 0 pet(s)");
        statusMessageLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        viewDetailsButton = new JButton("View Details");
        viewDetailsButton.addActionListener(e -> handleViewDetails());
        actions.add(viewDetailsButton);

        if (onApplyForAdoption != null) {
            JButton applyButton = new JButton("Apply for Adoption");
            applyButton.addActionListener(e -> handleApplySelected());
            actions.add(applyButton);
        }

        footer.add(statusMessageLabel, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);
        return footer;
    }

    private void handleApplySelected() {
        int selectedRow = resultsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an available pet row from the table first.",
                    "No Pet Selected",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        String petId = String.valueOf(tableModel.getValueAt(selectedRow, 0));
        Animal pet = petService.findPetById(petId);
        if (pet != null && onApplyForAdoption != null) {
            onApplyForAdoption.accept(pet);
        }
    }

    /**
     * Executes search by delegating all filtering logic to PetService.
     */
    public void handleSearch() {
        String petId = petIdField.getText().trim();
        String species = (String) speciesComboBox.getSelectedItem();
        String adoptionStatus = availableOnlyMode
                ? "Available"
                : (String) adoptionStatusComboBox.getSelectedItem();

        ArrayList<Animal> matchingPets = petService.findPets(petId, species, adoptionStatus);
        populateTable(matchingPets);

        if (matchingPets.isEmpty()) {
            statusMessageLabel.setText("No matching pets found.");
            JOptionPane.showMessageDialog(
                    this,
                    "No matching pets found.",
                    "Search Results",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    /**
     * Resets all search inputs and displays pets allowed in the current mode.
     */
    public void clearFilters() {
        petIdField.setText("");
        speciesComboBox.setSelectedIndex(0);        // "All"
        adoptionStatusComboBox.setSelectedIndex(0); // "All" (Admin) or "Available" (User)
        if (availableOnlyMode) {
            populateTable(petService.findPets(true));
        } else {
            populateTable(petService.getAllPets());
        }
    }

    /**
     * Displays detailed information for the currently selected row in the JTable.
     */
    private void handleViewDetails() {
        int selectedRow = resultsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a pet row from the table first.",
                    "No Pet Selected",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String petId = String.valueOf(tableModel.getValueAt(selectedRow, 0));
        Animal pet = petService.findPetById(petId);
        if (pet == null) {
            return;
        }

        Window window = SwingUtilities.getWindowAncestor(this);
        Frame owner = (window instanceof Frame) ? (Frame) window : null;
        PetDetailsDialog detailsDialog = new PetDetailsDialog(owner, pet, onApplyForAdoption);
        detailsDialog.setVisible(true);
    }

    /**
     * Populates the JTable rows using the given list of Animal objects.
     */
    private void populateTable(ArrayList<Animal> pets) {
        tableModel.setRowCount(0);

        for (Animal pet : pets) {
            Object[] rowData = {
                pet.getPetId(),
                pet.getName(),
                pet.getSpecies(),
                pet.getGender(),
                pet.getAge(),
                pet.getVaccinationStatusText(),
                pet.getAdoptionStatus()
            };
            tableModel.addRow(rowData);
        }

        statusMessageLabel.setText("Showing " + pets.size() + " pet(s)");
    }
}
