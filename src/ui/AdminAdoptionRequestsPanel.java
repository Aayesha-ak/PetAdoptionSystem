package ui;

import exceptions.AlreadyAdoptedException;
import exceptions.InvalidAdoptionException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.Admin;
import model.Adoption;
import service.AdoptionService;

/**
 * AdminAdoptionRequestsPanel allows an Admin to view all adoption requests,
 * inspect complete request details, and Approve or Reject pending requests.
 */
public class AdminAdoptionRequestsPanel extends JPanel {

    private final AdoptionService adoptionService;
    private Admin currentAdmin;

    private JComboBox<String> statusFilterCombo;
    private DefaultTableModel tableModel;
    private JTable requestsTable;
    private JLabel countLabel;

    public AdminAdoptionRequestsPanel(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createHeaderBar(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createFooterPanel(), BorderLayout.SOUTH);

        refreshRequests();
    }

    private JPanel createHeaderBar() {
        JPanel top = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Adoption Request Management");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        statusFilterCombo = new JComboBox<>(new String[] { "All", "Pending", "Approved", "Rejected" });
        statusFilterCombo.addActionListener(e -> refreshRequests());

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshRequests());

        controls.add(new JLabel("Filter Status:"));
        controls.add(statusFilterCombo);
        controls.add(refreshBtn);

        top.add(titleLabel, BorderLayout.WEST);
        top.add(controls, BorderLayout.EAST);
        return top;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Submitted Adoption Requests"));

        String[] columns = {
            "Adoption ID",
            "Pet ID",
            "Pet Name",
            "Adopter Name",
            "Request Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        requestsTable = new JTable(tableModel);
        requestsTable.setRowHeight(24);
        requestsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        requestsTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        panel.add(new JScrollPane(requestsTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        countLabel = new JLabel("Total Requests: 0");
        countLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton detailsBtn = new JButton("View Details");
        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");

        detailsBtn.addActionListener(e -> handleViewDetails());
        approveBtn.addActionListener(e -> handleApprove());
        rejectBtn.addActionListener(e -> handleReject());

        actions.add(detailsBtn);
        actions.add(approveBtn);
        actions.add(rejectBtn);

        footer.add(countLabel, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);
        return footer;
    }

    public void setCurrentAdmin(Admin admin) {
        this.currentAdmin = admin;
        statusFilterCombo.setSelectedIndex(0);
        refreshRequests();
    }

    public void refreshRequests() {
        tableModel.setRowCount(0);
        String selectedStatus = (String) statusFilterCombo.getSelectedItem();
        ArrayList<Adoption> requests = adoptionService.getAdoptionRequestsByStatus(selectedStatus);

        for (Adoption adoption : requests) {
            Object[] row = {
                adoption.getAdoptionId(),
                adoption.getPet().getPetId(),
                adoption.getPet().getName(),
                adoption.getAdopter().getName(),
                adoption.getStatus()
            };
            tableModel.addRow(row);
        }
        countLabel.setText("Showing Requests: " + requests.size());
    }

    private Adoption getSelectedAdoption() {
        int row = requestsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an adoption request row first.",
                    "No Request Selected",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return null;
        }
        String adoptionId = String.valueOf(tableModel.getValueAt(row, 0));
        return adoptionService.findAdoptionById(adoptionId);
    }

    private void handleViewDetails() {
        Adoption adoption = getSelectedAdoption();
        if (adoption == null) {
            return;
        }

        String remarksText = adoption.getRemarks().isEmpty() ? "None" : adoption.getRemarks();
        String details = "Adoption ID: " + adoption.getAdoptionId()
                + "\nRequest Date: " + adoption.getRequestDate()
                + "\nRequest Status: " + adoption.getStatus()
                + "\n\n--- Pet Information ---"
                + "\nPet ID: " + adoption.getPet().getPetId()
                + "\nPet Name: " + adoption.getPet().getName()
                + "\nSpecies: " + adoption.getPet().getSpecies()
                + "\nAge: " + adoption.getPet().getAge() + " year(s)"
                + "\nVaccination: " + adoption.getPet().getVaccinationStatusText()
                + "\nPet Adoption Status: " + adoption.getPet().getAdoptionStatus()
                + "\n\n--- Adopter Information ---"
                + "\nAdopter ID: " + adoption.getAdopter().getAdopterId()
                + "\nAdopter Name: " + adoption.getAdopter().getName()
                + "\nContact Number: " + adoption.getAdopter().getContactNumber()
                + "\nAdopter Age: " + adoption.getAdopter().getAge()
                + "\nAddress: " + adoption.getAdopter().getAddress()
                + "\nRemarks: " + remarksText;

        JOptionPane.showMessageDialog(
                this,
                details,
                "Adoption Request Details - " + adoption.getAdoptionId(),
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void handleApprove() {
        Adoption adoption = getSelectedAdoption();
        if (adoption == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Approve adoption request " + adoption.getAdoptionId()
                        + " for " + adoption.getPet().getName()
                        + " (" + adoption.getPet().getPetId() + ") by "
                        + adoption.getAdopter().getName() + "?",
                "Confirm Approval",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            adoptionService.approveRequest(adoption.getAdoptionId(), currentAdmin);
            refreshRequests();
            JOptionPane.showMessageDialog(
                    this,
                    "Adoption request " + adoption.getAdoptionId() + " approved!\n"
                            + adoption.getPet().getName() + " is now marked as Adopted.",
                    "Approved",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (AlreadyAdoptedException | InvalidAdoptionException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Approval Blocked",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void handleReject() {
        Adoption adoption = getSelectedAdoption();
        if (adoption == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Reject adoption request " + adoption.getAdoptionId()
                        + " for " + adoption.getPet().getName() + "?",
                "Confirm Rejection",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            adoptionService.rejectRequest(adoption.getAdoptionId(), currentAdmin);
            refreshRequests();
            JOptionPane.showMessageDialog(
                    this,
                    "Adoption request " + adoption.getAdoptionId() + " rejected.\n"
                            + adoption.getPet().getName() + " remains Available for Adoption.",
                    "Rejected",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (InvalidAdoptionException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Rejection Error",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
