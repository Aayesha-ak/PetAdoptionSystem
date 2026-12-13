package ui;

import interfaces.Adoptable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Animal;
import model.Cat;
import model.Dog;
import service.PetService;

/**
 * PetRegistrationPanel provides the Swing GUI form to register new pets
 * and displays all registered pets from the ArrayList inside a JTable.
 */
public class PetRegistrationPanel extends JPanel {

    private final PetService petService;

    // Form components
    private JTextField nameField;
    private JComboBox<String> speciesComboBox;
    private JComboBox<String> genderComboBox;
    private JTextField ageField;
    private JComboBox<String> vaccinationComboBox;
    private JButton registerButton;
    private JButton clearButton;

    // Table components
    private DefaultTableModel tableModel;
    private JTable petTable;
    private JLabel totalCountLabel;

    public PetRegistrationPanel(PetService petService) {
        this.petService = petService;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createFormPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createFooterPanel(), BorderLayout.SOUTH);

        refreshPetTable();
    }

    /**
     * Builds the Pet Registration form using labels, text fields, dropdowns, and buttons.
     */
    private JPanel createFormPanel() {
        JPanel container = new JPanel(new BorderLayout(8, 8));
        container.setBorder(BorderFactory.createTitledBorder("Register a New Pet"));

        JPanel fieldsPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        fieldsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        nameField = new JTextField();
        speciesComboBox = new JComboBox<>(new String[] { "Dog", "Cat" });
        genderComboBox = new JComboBox<>(new String[] { "Male", "Female" });
        ageField = new JTextField();
        vaccinationComboBox = new JComboBox<>(new String[] { "Vaccinated", "Not Vaccinated" });

        fieldsPanel.add(new JLabel("Pet Name:"));
        fieldsPanel.add(nameField);

        fieldsPanel.add(new JLabel("Species:"));
        fieldsPanel.add(speciesComboBox);

        fieldsPanel.add(new JLabel("Gender:"));
        fieldsPanel.add(genderComboBox);

        fieldsPanel.add(new JLabel("Age (in years):"));
        fieldsPanel.add(ageField);

        fieldsPanel.add(new JLabel("Vaccination Status:"));
        fieldsPanel.add(vaccinationComboBox);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        registerButton = new JButton("Register Pet");
        clearButton = new JButton("Clear");

        // Button click listeners
        registerButton.addActionListener(e -> handleRegisterPet());
        clearButton.addActionListener(e -> clearForm());

        buttonPanel.add(clearButton);
        buttonPanel.add(registerButton);

        container.add(fieldsPanel, BorderLayout.CENTER);
        container.add(buttonPanel, BorderLayout.SOUTH);
        return container;
    }

    /**
     * Builds the JTable inside a JScrollPane to display registered pets.
     */
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Registered Pets"));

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

        // Make table cells non-editable directly by the user
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        petTable = new JTable(tableModel);
        petTable.setRowHeight(24);
        petTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(petTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalCountLabel = new JLabel("Total Registered Pets: 0");
        totalCountLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        footer.add(totalCountLabel);
        return footer;
    }

    /**
     * Validates form inputs, creates a Dog or Cat object using Polymorphism,
     * registers it via PetService, and refreshes the JTable.
     */
    private void handleRegisterPet() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pet Name cannot be empty.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            nameField.requestFocus();
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid whole number for Age.",
                    "Invalid Age",
                    JOptionPane.ERROR_MESSAGE
            );
            ageField.requestFocus();
            return;
        }

        if (age < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Age cannot be negative.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            ageField.requestFocus();
            return;
        }

        String species = (String) speciesComboBox.getSelectedItem();
        String gender = (String) genderComboBox.getSelectedItem();
        boolean isVaccinated = "Vaccinated".equals(vaccinationComboBox.getSelectedItem());

        // Polymorphism: Animal reference holding either a Dog or Cat object
        Animal newPet;
        if ("Dog".equals(species)) {
            newPet = isVaccinated ? new Dog(name, age, true) : new Dog(name, age);
        } else {
            newPet = isVaccinated ? new Cat(name, age, true) : new Cat(name, age);
        }
        newPet.setGender(gender);

        if (petService.registerPet(newPet)) {
            refreshPetTable();
            clearForm();
            JOptionPane.showMessageDialog(
                    this,
                    "Pet registered successfully!\nAssigned Pet ID: " + newPet.getPetId(),
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not register pet due to duplicate ID.",
                    "Registration Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Clears the input fields back to default values.
     */
    private void clearForm() {
        nameField.setText("");
        ageField.setText("");
        speciesComboBox.setSelectedIndex(0);
        genderComboBox.setSelectedIndex(0);
        vaccinationComboBox.setSelectedIndex(0);
        nameField.requestFocus();
    }

    /**
     * Reloads all rows in the JTable from PetService's ArrayList<Animal>.
     */
    public void refreshPetTable() {
        tableModel.setRowCount(0); // Clear old rows

        ArrayList<Animal> pets = petService.getAllPets();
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

        totalCountLabel.setText("Total Registered Pets: " + pets.size());
    }
}
