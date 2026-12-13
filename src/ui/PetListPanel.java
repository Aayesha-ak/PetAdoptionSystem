package ui;

import interfaces.Adoptable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Animal;
import service.PetService;

/**
 * PetListPanel displays pets from PetService's ArrayList inside a JTable
 * and allows inspecting full details of a selected pet.
 *
 * Reused by both dashboards:
 * - Admin ("View All Pets"): availableOnly = false
 * - User ("Browse Available Pets"): availableOnly = true
 */
public class PetListPanel extends JPanel {

    private final PetService petService;
    private final boolean availableOnly;
    private final Consumer<Animal> onApplyForAdoption;

    private DefaultTableModel tableModel;
    private JTable petTable;
    private JLabel countLabel;

    public PetListPanel(PetService petService, boolean availableOnly, String title) {
        this(petService, availableOnly, title, null);
    }

    public PetListPanel(PetService petService, boolean availableOnly, String title,
            Consumer<Animal> onApplyForAdoption) {
        this.petService = petService;
        this.availableOnly = availableOnly;
        this.onApplyForAdoption = onApplyForAdoption;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createHeaderBar(title), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createFooterPanel(), BorderLayout.SOUTH);

        refreshList();
    }

    private JPanel createHeaderBar(String title) {
        JPanel top = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshList());

        top.add(titleLabel, BorderLayout.WEST);
        top.add(refreshBtn, BorderLayout.EAST);
        return top;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Pet List"));

        String[] columns = {
            "Pet ID",
            "Name",
            "Species",
            "Gender",
            "Age (yrs)",
            "Vaccination Status",
            "Adoption Status",
            "Adoption Fee (Rs.)"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        petTable = new JTable(tableModel);
        petTable.setRowHeight(24);
        petTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        petTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        petTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && petTable.getSelectedRow() >= 0) {
                    showSelectedPetDetails();
                }
            }
        });

        panel.add(new JScrollPane(petTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        countLabel = new JLabel("Total Pets: 0");
        countLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton detailsBtn = new JButton("View Details");
        detailsBtn.addActionListener(e -> showSelectedPetDetails());
        actions.add(detailsBtn);

        if (onApplyForAdoption != null) {
            JButton applyBtn = new JButton("Apply for Adoption");
            applyBtn.addActionListener(e -> handleApplySelected());
            actions.add(applyBtn);
        }

        footer.add(countLabel, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);
        return footer;
    }

    private void handleApplySelected() {
        int selectedRow = petTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an available pet from the table first.",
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
     * Reloads the JTable directly from PetService's ArrayList.
     */
    public void refreshList() {
        tableModel.setRowCount(0);

        ArrayList<Animal> pets = availableOnly
                ? petService.findPets(true)
                : petService.getAllPets();

        for (Animal pet : pets) {
            Object[] rowData = {
                pet.getPetId(),
                pet.getName(),
                pet.getSpecies(),
                pet.getGender(),
                pet.getAge(),
                pet.getVaccinationStatusText(),
                pet.getAdoptionStatus(),
                Adoptable.DEFAULT_ADOPTION_FEE
            };
            tableModel.addRow(rowData);
        }

        String prefix = availableOnly ? "Available Pets: " : "Total Registered Pets: ";
        countLabel.setText(prefix + pets.size());
    }

    private void showSelectedPetDetails() {
        int selectedRow = petTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a pet from the table to view its details.",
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
}
