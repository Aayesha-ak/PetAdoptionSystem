package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.Adoption;
import model.User;
import service.AdoptionService;

/**
 * MyAdoptionRequestsPanel displays adoption requests submitted by the
 * currently logged-in User only.
 */
public class MyAdoptionRequestsPanel extends JPanel {

    private final AdoptionService adoptionService;
    private User currentUser;

    private DefaultTableModel tableModel;
    private JTable requestsTable;
    private JLabel countLabel;

    public MyAdoptionRequestsPanel(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createHeaderBar(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createFooterPanel(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderBar() {
        JPanel top = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("My Adoption Requests");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshRequests());

        top.add(titleLabel, BorderLayout.WEST);
        top.add(refreshBtn, BorderLayout.EAST);
        return top;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Submitted Requests"));

        String[] columns = {
            "Adoption ID",
            "Pet ID",
            "Pet Name",
            "Request Date",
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

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JButton detailsBtn = new JButton("View Request Details");
        detailsBtn.addActionListener(e -> showSelectedDetails());
        actions.add(detailsBtn);

        footer.add(countLabel, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);
        return footer;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        refreshRequests();
    }

    /**
     * Reloads only the currently logged-in user's adoption requests.
     */
    public void refreshRequests() {
        tableModel.setRowCount(0);
        if (currentUser == null) {
            countLabel.setText("Total Requests: 0");
            return;
        }

        ArrayList<Adoption> myRequests = adoptionService.getAdoptionRequests(currentUser.getUserId());
        for (Adoption adoption : myRequests) {
            Object[] row = {
                adoption.getAdoptionId(),
                adoption.getPet().getPetId(),
                adoption.getPet().getName(),
                adoption.getRequestDate(),
                adoption.getStatus()
            };
            tableModel.addRow(row);
        }
        countLabel.setText("Total Requests: " + myRequests.size());
    }

    private void showSelectedDetails() {
        int row = requestsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a request from the table first.",
                    "No Request Selected",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String adoptionId = String.valueOf(tableModel.getValueAt(row, 0));
        Adoption adoption = adoptionService.findAdoptionById(adoptionId);
        if (adoption == null) {
            return;
        }

        String remarksText = adoption.getRemarks().isEmpty() ? "None" : adoption.getRemarks();
        String message = "Adoption ID: " + adoption.getAdoptionId()
                + "\nRequest Date: " + adoption.getRequestDate()
                + "\nRequest Status: " + adoption.getStatus()
                + "\n\nPet: " + adoption.getPet().getName()
                + " (" + adoption.getPet().getPetId() + ", " + adoption.getPet().getSpecies() + ")"
                + "\nAddress Submitted: " + adoption.getAdopter().getAddress()
                + "\nRemarks: " + remarksText;

        JOptionPane.showMessageDialog(
                this,
                message,
                "Adoption Request - " + adoption.getAdoptionId(),
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
