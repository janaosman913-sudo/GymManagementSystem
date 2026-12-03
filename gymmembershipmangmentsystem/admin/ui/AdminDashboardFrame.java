/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gymmembershipmangmentsystem.admin.ui;

/**
 *
 * @author user
 */ 

 
import gymmembershipmangmentsystem.admin.auth.AuthContext;
import gymmembershipmangmentsystem.admin.auth.Role;
import gymmembershipmangmentsystem.admin.model.Member;
import gymmembershipmangmentsystem.admin.model.MembershipPlan;
import gymmembershipmangmentsystem.admin.model.Trainer;
import gymmembershipmangmentsystem.admin.service.AdminService;
import gymmembershipmangmentsystem.admin.storage.CsvStorage;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class AdminDashboardFrame extends JFrame {

    private final AuthContext authContext = new AuthContext(Role.ADMIN);
    private final CsvStorage csvStorage = new CsvStorage();
    private final AdminService adminService = new AdminService(authContext, csvStorage);

    private final List<JButton> adminOnlyButtons = new ArrayList<>();
    private JLabel roleStatusLabel;

    private List<Member> displayedMembers = new ArrayList<>();
    private List<Trainer> displayedTrainers = new ArrayList<>();
    private List<MembershipPlan> displayedPlans = new ArrayList<>();

    public AdminDashboardFrame() {
        setTitle("Gym Management System - Administrative Module (Swing)");
        setSize(980, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildRoleBar(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("1a. Member Management", buildMemberPanel());
        tabbedPane.addTab("1b. Trainer Management", buildTrainerPanel());
        tabbedPane.addTab("1c. Membership Plans", buildPlanPanel());

        add(tabbedPane, BorderLayout.CENTER);

        refreshPermissions();
    }

    private JPanel buildRoleBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, java.awt.Color.LIGHT_GRAY));

        JComboBox<Role> roleCombo = new JComboBox<>(Role.values());
        roleCombo.setSelectedItem(authContext.getCurrentRole());

        roleStatusLabel = new JLabel();
        roleCombo.addActionListener(e -> {
            authContext.setCurrentRole((Role) roleCombo.getSelectedItem());
            refreshPermissions();
        });

        panel.add(new JLabel("Active Role:"));
        panel.add(roleCombo);
        panel.add(roleStatusLabel);
        return panel;
    }

    private void refreshPermissions() {
        boolean isAdmin = authContext.canManageAdminData();
        for (JButton btn : adminOnlyButtons) {
            btn.setEnabled(isAdmin);
        }
        roleStatusLabel.setText(isAdmin
                ? "Full Admin Access (Add, Update, Delete enabled; auto-saves to ./data/*.csv)"
                : "Read-Only Access (" + authContext.getCurrentRole() + " can view records only)");
    }

    private JButton createAdminButton(String text) {
        JButton button = new JButton(text);
        adminOnlyButtons.add(button);
        return button;
    }

      private JPanel buildMemberPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JTextField searchField = new JTextField(25);
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Search Members:"));
        topPanel.add(searchField);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Member ID", "Full Name", "Phone", "Email"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        reloadMemberTable(model, "");

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < displayedMembers.size()) {
                    Member selected = displayedMembers.get(row);
                    idField.setText(selected.getId());
                    nameField.setText(selected.getFullName());
                    phoneField.setText(selected.getPhone());
                    emailField.setText(selected.getEmail());
                }
            }
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { reloadMemberTable(model, searchField.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { reloadMemberTable(model, searchField.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { reloadMemberTable(model, searchField.getText()); }
        });

        JButton addBtn = createAdminButton("Add Member");
        addBtn.addActionListener(e -> {
            try {
                if (idField.getText().trim().isEmpty() || nameField.getText().trim().isEmpty()) {
                    showWarning("Member ID and Full Name are required.");
                    return;
                }
                adminService.addMember(new Member(
                        idField.getText().trim(),
                        nameField.getText().trim(),
                        phoneField.getText().trim(),
                        emailField.getText().trim()
                ));
                reloadMemberTable(model, searchField.getText());
                clearFields(idField, nameField, phoneField, emailField);
            } catch (SecurityException ex) {
                showError(ex.getMessage());
            }
        });

        JButton updateBtn = createAdminButton("Update Selected");
        updateBtn.addActionListener(e -> {
            try {
                int row = table.getSelectedRow();
                if (row < 0 || row >= displayedMembers.size()) {
                    showWarning("Select a member from the table to update.");
                    return;
                }
                Member selected = displayedMembers.get(row);
                adminService.updateMember(
                        selected,
                        idField.getText().trim(),
                        nameField.getText().trim(),
                        phoneField.getText().trim(),
                        emailField.getText().trim()
                );
                reloadMemberTable(model, searchField.getText());
            } catch (SecurityException ex) {
                showError(ex.getMessage());
            }
        });

        JButton deleteBtn = createAdminButton("Delete Selected");
        deleteBtn.addActionListener(e -> {
            try {
                int row = table.getSelectedRow();
                if (row >= 0 && row < displayedMembers.size()) {
                    Member selected = displayedMembers.get(row);
                    adminService.deleteMember(selected);
                    reloadMemberTable(model, searchField.getText());
                    clearFields(idField, nameField, phoneField, emailField);
                }
            } catch (SecurityException ex) {
                showError(ex.getMessage());
            }
        });

        JPanel formGrid = new JPanel(new GridLayout(2, 4, 8, 8));
        formGrid.add(new JLabel("Member ID"));
        formGrid.add(new JLabel("Full Name"));
        formGrid.add(new JLabel("Phone"));
        formGrid.add(new JLabel("Email"));
        formGrid.add(idField);
        formGrid.add(nameField);
        formGrid.add(phoneField);
        formGrid.add(emailField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.add(formGrid, BorderLayout.CENTER);
        bottomPanel.add(btnPanel, BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void reloadMemberTable(DefaultTableModel model, String query) {
        model.setRowCount(0);
        displayedMembers = adminService.searchMembers(query);
        for (Member m : displayedMembers) {
            model.addRow(new Object[]{m.getId(), m.getFullName(), m.getPhone(), m.getEmail()});
        }
    }

    private JPanel buildTrainerPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JTextField searchField = new JTextField(25);
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Search Trainers:"));
        topPanel.add(searchField);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Trainer ID", "Trainer Name", "Specialty", "Phone"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        reloadTrainerTable(model, "");

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField specField = new JTextField();
        JTextField phoneField = new JTextField();

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < displayedTrainers.size()) {
                    Trainer selected = displayedTrainers.get(row);
                    idField.setText(selected.getId());
                    nameField.setText(selected.getName());
                    specField.setText(selected.getSpecialty());
                    phoneField.setText(selected.getPhone());
                }
            }
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { reloadTrainerTable(model, searchField.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { reloadTrainerTable(model, searchField.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { reloadTrainerTable(model, searchField.getText()); }
        });

        JButton addBtn = createAdminButton("Add Trainer");
        addBtn.addActionListener(e -> {
            try {
                if (idField.getText().trim().isEmpty() || nameField.getText().trim().isEmpty()) {
                    showWarning("Trainer ID and Name are required.");
                    return;
                }
                adminService.addTrainer(new Trainer(
                        idField.getText().trim(),
                        nameField.getText().trim(),
                        specField.getText().trim(),
                        phoneField.getText().trim()
                ));
                reloadTrainerTable(model, searchField.getText());
                clearFields(idField, nameField, specField, phoneField);
            } catch (SecurityException ex) {
                showError(ex.getMessage());
            }
        });

        JButton updateBtn = createAdminButton("Update Selected");
        updateBtn.addActionListener(e -> {
            try {
                int row = table.getSelectedRow();
                if (row < 0 || row >= displayedTrainers.size()) {
                    showWarning("Select a trainer from the table to update.");
                    return;
                }
                Trainer selected = displayedTrainers.get(row);
                adminService.updateTrainer(
                        selected,
                        idField.getText().trim(),
                        nameField.getText().trim(),
                        specField.getText().trim(),
                        phoneField.getText().trim()
                );
                reloadTrainerTable(model, searchField.getText());
            } catch (SecurityException ex) {
                showError(ex.getMessage());
            }
        });

        JButton deleteBtn = createAdminButton("Delete Selected");
        deleteBtn.addActionListener(e -> {
            try {
                int row = table.getSelectedRow();
                if (row >= 0 && row < displayedTrainers.size()) {
                    Trainer selected = displayedTrainers.get(row);
                    adminService.deleteTrainer(selected);
                    reloadTrainerTable(model, searchField.getText());
                    clearFields(idField, nameField, specField, phoneField);
                }
            } catch (SecurityException ex) {
                showError(ex.getMessage());
            }
        });

        JPanel formGrid = new JPanel(new GridLayout(2, 4, 8, 8));
        formGrid.add(new JLabel("Trainer ID"));
        formGrid.add(new JLabel("Trainer Name"));
        formGrid.add(new JLabel("Specialty"));
        formGrid.add(new JLabel("Phone"));
        formGrid.add(idField);
        formGrid.add(nameField);
        formGrid.add(specField);
        formGrid.add(phoneField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.add(formGrid, BorderLayout.CENTER);
        bottomPanel.add(btnPanel, BorderLayout.SOUTH);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void reloadTrainerTable(DefaultTableModel model, String query) {
        model.setRowCount(0);
        displayedTrainers = adminService.searchTrainers(query);
        for (Trainer t : displayedTrainers) {
            model.addRow(new Object[]{t.getId(), t.getName(), t.getSpecialty(), t.getPhone()});
        }
    }

     private JPanel buildPlanPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Plan ID", "Plan Name", "Price", "Duration (Months)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        reloadPlanTable(model);

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField durationField = new JTextField();

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < displayedPlans.size()) {
                    MembershipPlan selected = displayedPlans.get(row);
                    idField.setText(selected.getPlanId());
                    nameField.setText(selected.getPlanName());
                    priceField.setText(String.valueOf(selected.getPrice()));
                    durationField.setText(String.valueOf(selected.getDurationMonths()));
                }
            }
        });

        JButton createBtn = createAdminButton("Create Plan");
        createBtn.addActionListener(e -> {
            try {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                double price = Double.parseDouble(priceField.getText().trim());
                int duration = Integer.parseInt(durationField.getText().trim());

                if (id.isEmpty() || name.isEmpty()) {
                    showWarning("Plan ID and Plan Name are required.");
                    return;
                }
                adminService.createPlan(new MembershipPlan(id, name, price, duration));
                reloadPlanTable(model);
                clearFields(idField, nameField, priceField, durationField);
            } catch (NumberFormatException ex) {
                showWarning("Price must be a valid number and Duration must be an integer.");
            } catch (SecurityException ex) {
                showError(ex.getMessage());
            }
        });

        JButton updateBtn = createAdminButton("Update Selected Plan");
        updateBtn.addActionListener(e -> {
            try {
                int row = table.getSelectedRow();
                if (row < 0 || row >= displayedPlans.size()) {
                    showWarning("Select a plan from the table to update.");
                    return;
                }
                MembershipPlan selected = displayedPlans.get(row);
                adminService.updatePlan(
                        selected,
                        idField.getText().trim(),
                        nameField.getText().trim(),
                        Double.parseDouble(priceField.getText().trim()),
                        Integer.parseInt(durationField.getText().trim())
                );
                reloadPlanTable(model);
            } catch (NumberFormatException ex) {
                showWarning("Price must be a valid number and Duration must be an integer.");
            } catch (SecurityException ex) {
                showError(ex.getMessage());
            }
        });

        JPanel formGrid = new JPanel(new GridLayout(2, 4, 8, 8));
        formGrid.add(new JLabel("Plan ID"));
        formGrid.add(new JLabel("Plan Name"));
        formGrid.add(new JLabel("Price"));
        formGrid.add(new JLabel("Duration (Months)"));
        formGrid.add(idField);
        formGrid.add(nameField);
        formGrid.add(priceField);
        formGrid.add(durationField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.add(createBtn);
        btnPanel.add(updateBtn);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.add(formGrid, BorderLayout.CENTER);
        bottomPanel.add(btnPanel, BorderLayout.SOUTH);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void reloadPlanTable(DefaultTableModel model) {
        model.setRowCount(0);
        displayedPlans = new ArrayList<>(adminService.getPlans());
        for (MembershipPlan p : displayedPlans) {
            model.addRow(new Object[]{p.getPlanId(), p.getPlanName(), p.getPrice(), p.getDurationMonths()});
        }
    }

    private void clearFields(JTextField... fields) {
        for (JTextField f : fields) f.setText("");
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation / Notice", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Access Denied", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboardFrame().setVisible(true));
    }
}