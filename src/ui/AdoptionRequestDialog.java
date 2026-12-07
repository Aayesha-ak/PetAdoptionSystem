package ui;

import exceptions.AlreadyAdoptedException;
import exceptions.InvalidAdoptionException;
import interfaces.Adoptable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Adoption;
import model.Animal;
import model.User;
import service.AdoptionService;

/**
 * AdoptionRequestDialog opens a modal Swing form allowing a logged-in User
 * to submit an adoption request for a selected available pet.
 * Pre-fills User ID, Name, and Contact Number from the logged-in User.
 */
public class AdoptionRequestDialog extends JDialog {

    private final AdoptionService adoptionService;
    private final User loggedInUser;
    private final Animal selectedPet;
    private final Runnable onSubmitted;

    private JTextField ageField;
    private JTextField addressField;
    private JTextField remarksField;

    public AdoptionRequestDialog(Frame owner, AdoptionService adoptionService,
            User loggedInUser, Animal selectedPet, Runnable onSubmitted) {
        super(owner, "Apply for Adoption - " + selectedPet.getName(), true);
        this.adoptionService = adoptionService;
        this.loggedInUser = loggedInUser;
        this.selectedPet = selectedPet;
        this.onSubmitted = onSubmitted;

        setSize(480, 430);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        content.add(createPetSummaryPanel(), BorderLayout.NORTH);
        content.add(createAdopterFormPanel(), BorderLayout.CENTER);
        content.add(createButtonsPanel(), BorderLayout.SOUTH);

        add(content);
    }

    private JPanel createPetSummaryPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Selected Pet Details"));

        panel.add(new JLabel("Pet ID: " + selectedPet.getPetId()));
        panel.add(new JLabel("Name: " + selectedPet.getName()));
        panel.add(new JLabel("Species: " + selectedPet.getSpecies()));
        panel.add(new JLabel("Age: " + selectedPet.getAge() + " year(s)"));
        panel.add(new JLabel("Vaccination: " + selectedPet.getVaccinationStatusText()));
        panel.add(new JLabel("Adoption Fee: Rs. " + Adoptable.DEFAULT_ADOPTION_FEE));

        return panel;
    }

    private JPanel createAdopterFormPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Adopter Details"));

        JTextField userIdField = createReadOnlyField(loggedInUser.getUserId());
        JTextField nameField = createReadOnlyField(loggedInUser.getName());
        JTextField contactField = createReadOnlyField(loggedInUser.getContactNumber());

        ageField = new JTextField();
        addressField = new JTextField();
        remarksField = new JTextField();

        panel.add(new JLabel("User ID:"));
        panel.add(userIdField);
        panel.add(new JLabel("Adopter Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Contact Number:"));
        panel.add(contactField);
        panel.add(new JLabel("Your Age (18+):"));
        panel.add(ageField);
        panel.add(new JLabel("Home Address:"));
        panel.add(addressField);
        panel.add(new JLabel("Reason / Notes (optional):"));
        panel.add(remarksField);

        return panel;
    }

    private JTextField createReadOnlyField(String value) {
        JTextField field = new JTextField(value);
        field.setEditable(false);
        return field;
    }

    private JPanel createButtonsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton cancelBtn = new JButton("Cancel");
        JButton submitBtn = new JButton("Submit Adoption Request");

        cancelBtn.addActionListener(e -> dispose());
        submitBtn.addActionListener(e -> handleSubmit());

        panel.add(cancelBtn);
        panel.add(submitBtn);
        return panel;
    }

    private void handleSubmit() {
        int adopterAge;
        try {
            adopterAge = Integer.parseInt(ageField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid whole number for your age.",
                    "Invalid Age",
                    JOptionPane.ERROR_MESSAGE
            );
            ageField.requestFocus();
            return;
        }

        String address = addressField.getText().trim();
        String remarks = remarksField.getText().trim();

        try {
            Adoption created = adoptionService.submitAdoptionRequest(
                    loggedInUser,
                    selectedPet,
                    adopterAge,
                    address,
                    remarks
            );
            JOptionPane.showMessageDialog(
                    this,
                    "Adoption request submitted successfully!\nAdoption ID: "
                            + created.getAdoptionId()
                            + "\nPet: " + selectedPet.getName() + " (" + selectedPet.getPetId() + ")"
                            + "\nStatus: " + created.getStatus(),
                    "Request Submitted",
                    JOptionPane.INFORMATION_MESSAGE
            );
            if (onSubmitted != null) {
                onSubmitted.run();
            }
            dispose();
        } catch (AlreadyAdoptedException | InvalidAdoptionException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Cannot Submit Request",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
