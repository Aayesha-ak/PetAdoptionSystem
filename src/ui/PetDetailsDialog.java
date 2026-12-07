package ui;

import interfaces.Adoptable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.Animal;
import model.Dog;

/**
 * PetDetailsDialog displays complete information about a selected pet
 * and provides a prominent "Apply for Adoption" button when the pet
 * is available and opened from the User Dashboard.
 */
public class PetDetailsDialog extends JDialog {

    private final Animal pet;
    private final Consumer<Animal> onApplyForAdoption;

    private JButton applyButton;
    private JButton closeButton;

    public PetDetailsDialog(Frame owner, Animal pet, Consumer<Animal> onApplyForAdoption) {
        super(owner, "Pet Details - " + pet.getName(), true);
        this.pet = pet;
        this.onApplyForAdoption = onApplyForAdoption;

        setSize(440, 360);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel content = new JPanel(new BorderLayout(10, 12));
        content.setBorder(BorderFactory.createEmptyBorder(15, 16, 15, 16));
        content.add(createDetailsPanel(), BorderLayout.CENTER);
        content.add(createButtonsPanel(), BorderLayout.SOUTH);

        add(content);
    }

    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Pet Information"));

        String careNote = (pet instanceof Dog)
                ? "Needs daily walks and outdoor exercise."
                : "Comfortable indoors with a litter box.";

        panel.add(createBoldLabel("Pet ID:"));
        panel.add(new JLabel(pet.getPetId()));

        panel.add(createBoldLabel("Name:"));
        panel.add(new JLabel(pet.getName()));

        panel.add(createBoldLabel("Species:"));
        panel.add(new JLabel(pet.getSpecies()));

        panel.add(createBoldLabel("Age:"));
        panel.add(new JLabel(pet.getAge() + " year(s)"));

        panel.add(createBoldLabel("Vaccination Status:"));
        panel.add(new JLabel(pet.getVaccinationStatusText()));

        panel.add(createBoldLabel("Adoption Status:"));
        panel.add(new JLabel(pet.getAdoptionStatus()));

        panel.add(createBoldLabel("Adoption Fee:"));
        panel.add(new JLabel("Rs. " + Adoptable.DEFAULT_ADOPTION_FEE));

        panel.add(createBoldLabel("Care Note:"));
        panel.add(new JLabel(careNote));

        return panel;
    }

    private JLabel createBoldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        return label;
    }

    private JPanel createButtonsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        panel.add(closeButton);

        if (onApplyForAdoption != null && pet.isAvailableForAdoption()) {
            applyButton = new JButton("Apply for Adoption");
            applyButton.setFont(new Font("SansSerif", Font.BOLD, 12));
            applyButton.addActionListener(e -> {
                dispose();
                onApplyForAdoption.accept(pet);
            });
            panel.add(applyButton);
        }

        return panel;
    }
}
