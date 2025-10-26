package gui;

import model.Member;
import model.MemberManager;
import model.PremiumMember;
import model.RegularMember;
import model.SortingSearchingUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * MemberManagementGUI.java
 *
 * Dashboard-style Swing GUI for Member Management System.
 * - Back to Dashboard button added on every CRUD layout (Add, Update, Delete, View).
 * - MergeSort & Binary Search integration via SortingSearchingUtils.
 *
 * Place under: src/gui/MemberManagementGUI.java
 * Compile with: javac model/*.java gui/MemberManagementGUI.java
 * Run with: java gui.MemberManagementGUI
 */
public class MemberManagementGUI extends JFrame {
    private static final String DEFAULT_CSV = "member_data.csv";

    private CardLayout cardLayout;
    private JPanel cards;
    private MemberManager manager = new MemberManager();

    // shared table and model (for VIEW)
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;

    // Add form fields
    private JTextField addIdField, addFirstField, addLastField, addAgeField, addFeeField, addPerfField;
    private JCheckBox addTrainerBox;
    private JComboBox<String> addTypeBox;

    // Update form fields
    private JTextField updIdField, updFirstField, updLastField, updAgeField, updFeeField, updPerfField;
    private JCheckBox updTrainerBox;
    private JComboBox<String> updTypeBox;

    public MemberManagementGUI() {
        setTitle("Member Management System (Dashboard GUI)");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        cards.add(createMainMenuPanel(), "MAIN");
        cards.add(createMemberMenuPanel(), "MEMBER_MENU");
        cards.add(createAddPanel(), "ADD");
        cards.add(createUpdatePanel(), "UPDATE");
        cards.add(createDeletePanel(), "DELETE");
        cards.add(createViewPanel(), "VIEW");
        cards.add(createPerformancePanel(), "PERF");
        cards.add(createFilePanel(), "FILE");

        add(cards);
        showCard("MAIN");
        // prefer system look
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        setVisible(true);
    }

    // ---------- Utility to switch views ----------
    private void showCard(String name) {
        cardLayout.show(cards, name);
    }

    // ---------- Styled helper ----------
    private JPanel centerPanelWithTitle(String titleText) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(18, 18, 18, 18));
        JLabel title = new JLabel(titleText, SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(new EmptyBorder(8, 8, 16, 8));
        p.add(title, BorderLayout.NORTH);
        return p;
    }

    // ---------- MAIN MENU (Dashboard) ----------
    private JPanel createMainMenuPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(0xF2F5F7));
        JLabel header = new JLabel("Member Management Dashboard", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 28));
        header.setBorder(new EmptyBorder(18, 8, 18, 8));
        p.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 20, 20));
        grid.setBorder(new EmptyBorder(30, 60, 60, 60));
        grid.setBackground(new Color(0xF2F5F7));

        JButton membersBtn = bigButton("Member Management", "Add / Update / Delete / View members");
        JButton perfBtn = bigButton("Performance & Letters", "Issue reminders/appreciation, award discounts");
        JButton fileBtn = bigButton("File Operations", "Load / Save CSV");
        JButton viewBtn = bigButton("Quick View", "Show all members table");
        JButton exitBtn = bigButton("Exit", "Close application");
        JButton placeholder = bigButton("Help", "Quick instructions");

        grid.add(membersBtn);
        grid.add(perfBtn);
        grid.add(fileBtn);
        grid.add(viewBtn);
        grid.add(placeholder);
        grid.add(exitBtn);

        membersBtn.addActionListener(e -> showCard("MEMBER_MENU"));
        perfBtn.addActionListener(e -> showCard("PERF"));
        fileBtn.addActionListener(e -> showCard("FILE"));
        viewBtn.addActionListener(e -> { refreshTable(); showCard("VIEW"); });
        exitBtn.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Exit application?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        placeholder.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "Use the dashboard buttons to navigate. Load CSV first if you want to view sample data.\n" +
                            "Member Management -> Add/Update/Delete/View members.\nPerformance -> Letters and awards.\nFile -> Load/Save CSV.",
                    "Help", JOptionPane.INFORMATION_MESSAGE);
        });

        p.add(grid, BorderLayout.CENTER);
        return p;
    }

    private JButton bigButton(String title, String subtitle) {
        JButton b = new JButton("<html><center><b>" + title + "</b><br><small>" + subtitle + "</small></center></html>");
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        b.setBackground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(new Color(0xD0D7DC)));
        return b;
    }

    // ---------- MEMBER SUBMENU ----------
    private JPanel createMemberMenuPanel() {
        JPanel p = centerPanelWithTitle("Member Management");
        JPanel center = new JPanel(new GridLayout(1, 4, 20, 20));
        center.setBorder(new EmptyBorder(30, 60, 30, 60));
        center.setBackground(new Color(0xF2F5F7));

        JButton add = bigButton("Add Member", "Create a new member");
        JButton update = bigButton("Update Member", "Edit existing member");
        JButton del = bigButton("Delete Member", "Remove a member");
        JButton view = bigButton("View Members", "List and search members");

        center.add(add); center.add(update); center.add(del); center.add(view);

        add.addActionListener(e -> showCard("ADD"));
        update.addActionListener(e -> showCard("UPDATE"));
        del.addActionListener(e -> showCard("DELETE"));
        view.addActionListener(e -> { refreshTable(); showCard("VIEW"); });

        p.add(center, BorderLayout.CENTER);
        JButton back = new JButton("Back to Dashboard");
        back.addActionListener(e -> showCard("MAIN"));
        JPanel bottom = new JPanel(); bottom.setBackground(new Color(0xF2F5F7)); bottom.add(back);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    // ---------- ADD PANEL ----------
    private JPanel createAddPanel() {
        JPanel p = centerPanelWithTitle("Add New Member");
        p.setBackground(new Color(0xF2F5F7));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 200, 10, 200));
        form.setBackground(new Color(0xF2F5F7));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        // Row 0
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; addIdField = new JTextField(18); form.add(addIdField, gbc);
        gbc.gridx = 2; form.add(new JLabel("First Name:"), gbc);
        gbc.gridx = 3; addFirstField = new JTextField(18); form.add(addFirstField, gbc);

        // Row 1
        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("Last Name:"), gbc);
        gbc.gridx = 1; addLastField = new JTextField(18); form.add(addLastField, gbc);
        gbc.gridx = 2; form.add(new JLabel("Age:"), gbc);
        gbc.gridx = 3; addAgeField = new JTextField(18); form.add(addAgeField, gbc);

        // Row 2
        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1; addTypeBox = new JComboBox<>(new String[]{"Regular","Premium"}); form.add(addTypeBox, gbc);
        gbc.gridx = 2; form.add(new JLabel("Base Fee:"), gbc);
        gbc.gridx = 3; addFeeField = new JTextField(18); form.add(addFeeField, gbc);

        // Row 3
        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("Performance Rating:"), gbc);
        gbc.gridx = 1; addPerfField = new JTextField(18); form.add(addPerfField, gbc);
        gbc.gridx = 2; form.add(new JLabel("Personal Trainer:"), gbc);
        gbc.gridx = 3; addTrainerBox = new JCheckBox(); form.add(addTrainerBox, gbc);

        // Buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addBtn = new JButton("Add Member");
        JButton backToMain = new JButton("Back to Dashboard");
        btns.add(addBtn); btns.add(backToMain);

        addBtn.addActionListener(e -> {
            try {
                String id = addIdField.getText().trim();
                String fn = addFirstField.getText().trim();
                String ln = addLastField.getText().trim();
                if (id.isEmpty() || fn.isEmpty() || ln.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "ID, First and Last names are required.");
                    return;
                }
                int age = Integer.parseInt(addAgeField.getText().trim());
                double fee = Double.parseDouble(addFeeField.getText().trim());
                int perf = Integer.parseInt(addPerfField.getText().trim());
                String type = (String) addTypeBox.getSelectedItem();
                Member m;
                if ("Premium".equalsIgnoreCase(type)) m = new PremiumMember(id, fn, ln, age, fee, perf, addTrainerBox.isSelected());
                else m = new RegularMember(id, fn, ln, age, fee, perf);

                manager.addMember(m);
                JOptionPane.showMessageDialog(this, "Member added: " + m.getFullName());
                clearAddForm();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numeric values for Age, Base Fee and Performance.");
            }
        });

        backToMain.addActionListener(e -> {
            clearAddForm();
            showCard("MAIN");
        });

        p.add(form, BorderLayout.CENTER);
        JPanel bottom = new JPanel(); bottom.setBorder(new EmptyBorder(10,10,20,10)); bottom.add(btns);
        bottom.setBackground(new Color(0xF2F5F7));
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private void clearAddForm() {
        addIdField.setText("");
        addFirstField.setText("");
        addLastField.setText("");
        addAgeField.setText("");
        addFeeField.setText("");
        addPerfField.setText("");
        addTrainerBox.setSelected(false);
        addTypeBox.setSelectedIndex(0);
    }

    // ---------- UPDATE PANEL ----------
    private JPanel createUpdatePanel() {
        JPanel p = centerPanelWithTitle("Update Member");
        p.setBackground(new Color(0xF2F5F7));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER));
        top.setBackground(new Color(0xF2F5F7));
        JTextField searchId = new JTextField(18);
        JButton loadBtn = new JButton("Load Member");
        top.add(new JLabel("Enter ID to load:"));
        top.add(searchId);
        top.add(loadBtn);

        // form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 200, 10, 200));
        form.setBackground(new Color(0xF2F5F7));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;

        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; updIdField = new JTextField(18); updIdField.setEditable(false); form.add(updIdField, gbc);
        gbc.gridx = 2; form.add(new JLabel("First Name:"), gbc);
        gbc.gridx = 3; updFirstField = new JTextField(18); form.add(updFirstField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("Last Name:"), gbc);
        gbc.gridx = 1; updLastField = new JTextField(18); form.add(updLastField, gbc);
        gbc.gridx = 2; form.add(new JLabel("Age:"), gbc);
        gbc.gridx = 3; updAgeField = new JTextField(18); form.add(updAgeField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1; updTypeBox = new JComboBox<>(new String[]{"Regular","Premium"}); form.add(updTypeBox, gbc);
        gbc.gridx = 2; form.add(new JLabel("Base Fee:"), gbc);
        gbc.gridx = 3; updFeeField = new JTextField(18); form.add(updFeeField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; form.add(new JLabel("Performance:"), gbc);
        gbc.gridx = 1; updPerfField = new JTextField(18); form.add(updPerfField, gbc);
        gbc.gridx = 2; form.add(new JLabel("Trainer:"), gbc);
        gbc.gridx = 3; updTrainerBox = new JCheckBox(); form.add(updTrainerBox, gbc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton updateBtn = new JButton("Update Member");
        JButton backToMain = new JButton("Back to Dashboard");
        btns.add(updateBtn); btns.add(backToMain);

        loadBtn.addActionListener(e -> {
            String id = searchId.getText().trim();
            if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter an ID to load."); return; }
            Member m = manager.findById(id);
            if (m == null) { JOptionPane.showMessageDialog(this, "Member not found: " + id); return; }
            // populate fields
            updIdField.setText(m.getId());
            updFirstField.setText(m.getFirstName());
            updLastField.setText(m.getLastName());
            updAgeField.setText(String.valueOf(m.getAge()));
            updFeeField.setText(String.format("%.2f", m.getBaseFee()));
            updPerfField.setText(String.valueOf(m.getPerformanceRating()));
            updTypeBox.setSelectedItem(m.getMemberType());
            updTrainerBox.setSelected(m instanceof PremiumMember && ((PremiumMember)m).hasPersonalTrainer());
        });

        updateBtn.addActionListener(e -> {
            String id = updIdField.getText().trim();
            if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "Load a member first."); return; }
            Map<String,String> updates = new HashMap<>();
            updates.put("firstName", updFirstField.getText().trim());
            updates.put("lastName", updLastField.getText().trim());
            updates.put("age", updAgeField.getText().trim());
            updates.put("baseFee", updFeeField.getText().trim());
            updates.put("performanceRating", updPerfField.getText().trim());
            updates.put("hasPersonalTrainer", updTrainerBox.isSelected() ? "Y" : "N");
            boolean ok = manager.updateMember(id, updates);
            JOptionPane.showMessageDialog(this, ok ? "Member updated successfully." : "Update failed.");
        });

        backToMain.addActionListener(e -> showCard("MAIN"));

        p.add(top, BorderLayout.NORTH);
        p.add(form, BorderLayout.CENTER);
        JPanel bottom = new JPanel(); bottom.setBackground(new Color(0xF2F5F7)); bottom.add(btns);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    // ---------- DELETE PANEL ----------
    private JPanel createDeletePanel() {
        JPanel p = centerPanelWithTitle("Delete Member");
        p.setBackground(new Color(0xF2F5F7));
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(new Color(0xF2F5F7));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; center.add(new JLabel("Member ID to delete:"), gbc);
        JTextField deleteIdField = new JTextField(20);
        gbc.gridx = 1; center.add(deleteIdField, gbc);

        JButton delBtn = new JButton("Delete");
        JButton backBtn = new JButton("Back to Dashboard");
        gbc.gridx = 0; gbc.gridy = 1; center.add(delBtn, gbc);
        gbc.gridx = 1; center.add(backBtn, gbc);

        delBtn.addActionListener(e -> {
            String id = deleteIdField.getText().trim();
            if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter an ID."); return; }
            boolean ok = manager.deleteMember(id);
            JOptionPane.showMessageDialog(this, ok ? "Member deleted: " + id : "Member not found: " + id);
            deleteIdField.setText("");
        });

        backBtn.addActionListener(e -> showCard("MAIN"));

        p.add(center, BorderLayout.CENTER);
        return p;
    }

    // ---------- VIEW PANEL ----------
    private JPanel createViewPanel() {
        JPanel p = centerPanelWithTitle("View Members");
        p.setBackground(new Color(0xF2F5F7));
        tableModel = new DefaultTableModel(new Object[]{"ID","First","Last","Age","Type","BaseFee","Performance","Trainer","CalcFee"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(1000, 420));
        p.add(scroll, BorderLayout.CENTER);

        // Controls
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ctrl.setBackground(new Color(0xF2F5F7));
        searchField = new JTextField(14);
        JButton searchBtn = new JButton("Search");
        JButton clearBtn = new JButton("Clear");
        JButton refreshBtn = new JButton("Refresh");

        // New: binary search input/button
        JTextField binaryIdField = new JTextField(10);
        JButton binarySearchBtn = new JButton("Binary Search (by ID)");

        // New: sort by last name (merge sort) button
        JButton mergeSortBtn = new JButton("Sort by Last Name (MergeSort)");

        JButton backToMain = new JButton("Back to Dashboard");

        ctrl.add(new JLabel("Search (ID or name):"));
        ctrl.add(searchField);
        ctrl.add(searchBtn);
        ctrl.add(clearBtn);
        ctrl.add(new JLabel("  Binary ID:"));
        ctrl.add(binaryIdField);
        ctrl.add(binarySearchBtn);
        ctrl.add(mergeSortBtn);
        ctrl.add(refreshBtn);
        ctrl.add(backToMain);

        p.add(ctrl, BorderLayout.SOUTH);

        searchBtn.addActionListener(e -> {
            String q = searchField.getText().trim();
            if (q.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter search text."); return; }
            List<Member> results = new ArrayList<>();
            Member byId = manager.findById(q);
            if (byId != null) results.add(byId);
            results.addAll(manager.queryByName(q));
            results = results.stream().distinct().collect(Collectors.toList());
            populateTable(results);
        });

        clearBtn.addActionListener(e -> { searchField.setText(""); refreshTable(); });
        refreshBtn.addActionListener(e -> refreshTable());
        backToMain.addActionListener(e -> showCard("MAIN"));

        // Binary search listener (uses binary search method)
        binarySearchBtn.addActionListener(e -> {
            String id = binaryIdField.getText().trim();
            if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter ID for binary search."); return; }
            Member found = manager.searchMemberByIdBinary(id);
            if (found == null) {
                JOptionPane.showMessageDialog(this, "Member not found (binary search).");
            } else {
                populateTable(Collections.singletonList(found));
                JOptionPane.showMessageDialog(this, "Member found: " + found.getFullName());
            }
        });

        // Merge sort button - displays sorted list by last name
        mergeSortBtn.addActionListener(e -> {
            List<Member> sorted = manager.getMembersSortedByLastName();
            populateTable(sorted);
            JOptionPane.showMessageDialog(this, "Displayed members sorted by last name (Merge Sort).");
        });

        // double click to auto-load update form
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        String id = (String) tableModel.getValueAt(row, 0);
                        Member m = manager.findById(id);
                        if (m != null) {
                            // Load update panel values
                            updIdField.setText(m.getId());
                            updFirstField.setText(m.getFirstName());
                            updLastField.setText(m.getLastName());
                            updAgeField.setText(String.valueOf(m.getAge()));
                            updFeeField.setText(String.format("%.2f", m.getBaseFee()));
                            updPerfField.setText(String.valueOf(m.getPerformanceRating()));
                            updTypeBox.setSelectedItem(m.getMemberType());
                            updTrainerBox.setSelected(m instanceof PremiumMember && ((PremiumMember)m).hasPersonalTrainer());
                            showCard("UPDATE");
                        }
                    }
                }
            }
        });

        return p;
    }

    private void populateTable(List<Member> list) {
        tableModel.setRowCount(0);
        for (Member m : list) {
            String trainer = (m instanceof PremiumMember) ? (((PremiumMember) m).hasPersonalTrainer() ? "Y" : "N") : "";
            tableModel.addRow(new Object[]{
                    m.getId(), m.getFirstName(), m.getLastName(),
                    m.getAge(), m.getMemberType(), String.format("%.2f", m.getBaseFee()),
                    m.getPerformanceRating(), trainer, String.format("%.2f", m.calculateMonthlyFee())
            });
        }
    }

    private void refreshTable() {
        populateTable(new ArrayList<>(manager.getAllMembers()));
    }

    // ---------- PERFORMANCE PANEL ----------
    private JPanel createPerformancePanel() {
        JPanel p = centerPanelWithTitle("Performance & Letters");
        p.setBackground(new Color(0xF2F5F7));

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(new Color(0xF2F5F7));
        center.setBorder(new EmptyBorder(10, 50, 10, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12,12,12,12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row; center.add(new JLabel("Member ID:"), gbc);
        JTextField idField = new JTextField(16); gbc.gridx = 1; center.add(idField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; center.add(new JLabel("Discount Threshold:"), gbc);
        JTextField thresholdField = new JTextField("80", 8); gbc.gridx = 1; center.add(thresholdField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; JButton reminderBtn = new JButton("Issue Reminder Letter"); center.add(reminderBtn, gbc);
        gbc.gridx = 1; JButton appBtn = new JButton("Issue Appreciation Letter"); center.add(appBtn, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; JButton awardBtn = new JButton("Award Discount"); center.add(awardBtn, gbc);
        gbc.gridx = 1; JButton viewPerfBtn = new JButton("View Member Details"); center.add(viewPerfBtn, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; JButton enqueueBtn = new JButton("Enqueue Request (text)"); center.add(enqueueBtn, gbc);
        JTextField queueField = new JTextField("REMIND:M001", 12); gbc.gridx = 1; center.add(queueField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row; JButton processQBtn = new JButton("Process Queue"); center.add(processQBtn, gbc);
        gbc.gridx = 1; JButton backBtn = new JButton("Back to Dashboard"); center.add(backBtn, gbc);

        p.add(center, BorderLayout.CENTER);

        reminderBtn.addActionListener(e -> {
            String id = idField.getText().trim();
            if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter ID"); return; }
            manager.issueReminderLetter(id);
            JOptionPane.showMessageDialog(this, "Reminder created for " + id);
        });

        appBtn.addActionListener(e -> {
            String id = idField.getText().trim();
            if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter ID"); return; }
            manager.issueAppreciationLetter(id);
            JOptionPane.showMessageDialog(this, "Appreciation created for " + id);
        });

        awardBtn.addActionListener(e -> {
            String id = idField.getText().trim();
            if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter ID"); return; }
            try {
                int th = Integer.parseInt(thresholdField.getText().trim());
                manager.awardDiscountIfGoalAchieved(id, th);
                refreshTable();
                JOptionPane.showMessageDialog(this, "Award attempt finished (if eligible).");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid threshold.");
            }
        });

        viewPerfBtn.addActionListener(e -> {
            String id = idField.getText().trim();
            if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter ID"); return; }
            Member m = manager.findById(id);
            if (m == null) JOptionPane.showMessageDialog(this, "Member not found.");
            else JOptionPane.showMessageDialog(this, m.toString());
        });

        enqueueBtn.addActionListener(e -> {
            String req = queueField.getText().trim();
            if (req.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter request text"); return; }
            manager.enqueueRequest(req);
            JOptionPane.showMessageDialog(this, "Request enqueued: " + req);
        });

        processQBtn.addActionListener(e -> {
            manager.processAllRequests();
            refreshTable();
            JOptionPane.showMessageDialog(this, "Queue processed.");
        });

        backBtn.addActionListener(e -> showCard("MAIN"));
        return p;
    }

    // ---------- FILE PANEL ----------
    private JPanel createFilePanel() {
        JPanel p = centerPanelWithTitle("File Operations (CSV)");
        p.setBackground(new Color(0xF2F5F7));
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(new Color(0xF2F5F7));
        center.setBorder(new EmptyBorder(10, 120, 10, 120));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12,12,12,12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField fileField = new JTextField(DEFAULT_CSV, 40);
        JButton loadBtn = new JButton("Load CSV");
        JButton saveBtn = new JButton("Save CSV");
        JButton backBtn = new JButton("Back to Dashboard");

        gbc.gridx = 0; gbc.gridy = 0; center.add(new JLabel("Filename:"), gbc);
        gbc.gridx = 1; center.add(fileField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; center.add(loadBtn, gbc);
        gbc.gridx = 1; center.add(saveBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 2; center.add(backBtn, gbc);

        loadBtn.addActionListener(e -> {
            String f = fileField.getText().trim();
            if (f.isEmpty()) f = DEFAULT_CSV;
            manager.loadFromCSV(f);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Loaded " + manager.getAllMembers().size() + " members from " + f);
        });

        saveBtn.addActionListener(e -> {
            String f = fileField.getText().trim();
            if (f.isEmpty()) f = DEFAULT_CSV;
            manager.saveToCSV(f);
            JOptionPane.showMessageDialog(this, "Saved " + manager.getAllMembers().size() + " members to " + f);
        });

        backBtn.addActionListener(e -> showCard("MAIN"));

        p.add(center, BorderLayout.CENTER);
        return p;
    }

    // ---------- Main ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MemberManagementGUI::new);
    }
}
