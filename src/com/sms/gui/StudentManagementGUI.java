package com.sms.gui;

import com.sms.client.StudentClient;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

/**
 * StudentManagementGUI — main application window.
 *
 * Layout:
 *   NORTH  — Application header
 *   WEST   — Input form + action buttons + search
 *   CENTER — JTable showing student records
 *   SOUTH  — Status bar
 *
 * All network calls are offloaded to SwingWorker threads so the EDT
 * (Event Dispatch Thread) is never blocked — satisfying the "background
 * threads for responsive UI" requirement.
 */
public class StudentManagementGUI extends JFrame {

    // ── Colours ───────────────────────────────────────────────────────────────
    private static final Color C_HEADER  = new Color(0x1A237E);
    private static final Color C_ADD     = new Color(0x2E7D32);
    private static final Color C_UPDATE  = new Color(0x1565C0);
    private static final Color C_DELETE  = new Color(0xC62828);
    private static final Color C_NEUTRAL = new Color(0x546E7A);
    private static final Color C_ROW_ALT = new Color(0xE8EAF6);

    // ── Network ───────────────────────────────────────────────────────────────
    private static final String SERVER_HOST = "localhost";
    private static final int    SERVER_PORT = 5000;

    private final StudentClient client;

    // ── Form fields ───────────────────────────────────────────────────────────
    private JTextField tfName, tfRoll, tfDept, tfSem, tfMarks, tfSearch;

    // ── Table ─────────────────────────────────────────────────────────────────
    private JTable            table;
    private DefaultTableModel tableModel;

    // ── Status bar ────────────────────────────────────────────────────────────
    private JLabel lblStatus;

    // ─────────────────────────────────────────────────────────────────────────
    public StudentManagementGUI() {
        client = new StudentClient(SERVER_HOST, SERVER_PORT);
        buildUI();
        loadAllStudents();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  UI Construction
    // ══════════════════════════════════════════════════════════════════════════

    private void buildUI() {
        setTitle("Student Management System — MSIT, Dept. of IT");
        setSize(1000, 660);
        setMinimumSize(new Dimension(800, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        root.add(buildHeader(),    BorderLayout.NORTH);
        root.add(buildFormPanel(), BorderLayout.WEST);
        root.add(buildTablePanel(),BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        add(root);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_HEADER);
        p.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("📚  Multithreaded Student Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Dept. of Information Technology  |  4th Semester — CIC212");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(0xC5CAE9));

        p.add(title, BorderLayout.CENTER);
        p.add(sub,   BorderLayout.SOUTH);
        return p;
    }

    // ── Left form panel ───────────────────────────────────────────────────────
    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new BorderLayout(0, 8));
        outer.setPreferredSize(new Dimension(290, 0));

        // ── Input fields ──
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new TitledBorder("Student Details"));
        GridBagConstraints g = new GridBagConstraints();
        g.fill    = GridBagConstraints.HORIZONTAL;
        g.insets  = new Insets(4, 6, 4, 6);

        tfName  = new JTextField(16); tfName.setToolTipText("Full name");
        tfRoll  = new JTextField(16); tfRoll.setToolTipText("e.g. IT2024001");
        tfDept  = new JTextField(16); tfDept.setToolTipText("e.g. Information Technology");
        tfSem   = new JTextField(16); tfSem.setToolTipText("1 – 8");
        tfMarks = new JTextField(16); tfMarks.setToolTipText("0.0 – 100.0");

        String[] labels = {"Name", "Roll Number", "Department", "Semester", "Marks (%)"};
        JTextField[] fields = {tfName, tfRoll, tfDept, tfSem, tfMarks};

        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0;
            form.add(new JLabel(labels[i] + ":"), g);
            g.gridx = 1; g.weightx = 1;
            form.add(fields[i], g);
        }

        // ── CRUD buttons ──
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        btnPanel.setBorder(new EmptyBorder(4, 6, 4, 6));

        JButton btnAdd    = styledBtn("➕ Add",    C_ADD);
        JButton btnUpdate = styledBtn("✏️ Update", C_UPDATE);
        JButton btnDelete = styledBtn("🗑 Delete", C_DELETE);
        JButton btnClear  = styledBtn("✖ Clear",  C_NEUTRAL);

        btnAdd   .addActionListener(e -> doAdd());
        btnUpdate.addActionListener(e -> doUpdate());
        btnDelete.addActionListener(e -> doDelete());
        btnClear .addActionListener(e -> clearForm());

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        // ── Search section ──
        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBorder(new TitledBorder("Search by Roll Number"));
        GridBagConstraints gs = new GridBagConstraints();
        gs.fill   = GridBagConstraints.HORIZONTAL;
        gs.insets = new Insets(4, 6, 4, 6);

        tfSearch = new JTextField(16);
        JButton btnSearch  = styledBtn("🔍 Search",      C_UPDATE);
        JButton btnRefresh = styledBtn("🔄 Show All",    C_NEUTRAL);

        btnSearch .addActionListener(e -> doSearch());
        btnRefresh.addActionListener(e -> loadAllStudents());

        gs.gridx = 0; gs.gridy = 0; gs.gridwidth = 2;
        searchPanel.add(tfSearch, gs);
        gs.gridy = 1; gs.gridwidth = 1;
        searchPanel.add(btnSearch, gs);
        gs.gridx = 1;
        searchPanel.add(btnRefresh, gs);

        // ── Server info ──
        JLabel serverInfo = new JLabel("Server: " + SERVER_HOST + ":" + SERVER_PORT,
                                        SwingConstants.CENTER);
        serverInfo.setFont(new Font("Monospaced", Font.PLAIN, 10));
        serverInfo.setForeground(Color.GRAY);

        outer.add(form,        BorderLayout.NORTH);
        outer.add(btnPanel,    BorderLayout.CENTER);
        outer.add(searchPanel, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(outer,      BorderLayout.CENTER);
        wrapper.add(serverInfo, BorderLayout.SOUTH);
        return wrapper;
    }

    // ── Centre table panel ────────────────────────────────────────────────────
    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new TitledBorder("Student Records"));

        String[] cols = {"ID", "Name", "Roll Number", "Department", "Semester", "Marks (%)"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(C_HEADER);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(0x7986CB));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(0xE0E0E0));
        table.setIntercellSpacing(new Dimension(8, 4));

        // Alternate row colours
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : C_ROW_ALT);
                return c;
            }
        });

        // Column widths
        int[] widths = {50, 160, 120, 160, 80, 90};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Click on row → populate form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0)
                populateFormFromRow(table.getSelectedRow());
        });

        p.add(new JScrollPane(table), BorderLayout.CENTER);

        // Row count label
        JLabel rowCount = new JLabel();
        rowCount.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        rowCount.setBorder(new EmptyBorder(2, 6, 2, 0));
        tableModel.addTableModelListener(e -> rowCount.setText(tableModel.getRowCount() + " record(s)"));
        p.add(rowCount, BorderLayout.SOUTH);

        return p;
    }

    // ── Status bar ────────────────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new CompoundBorder(new EtchedBorder(), new EmptyBorder(2, 8, 2, 8)));
        lblStatus = new JLabel("Ready");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        p.add(lblStatus, BorderLayout.WEST);
        return p;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private JButton styledBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Actions (all network calls via SwingWorker to keep EDT responsive)
    // ══════════════════════════════════════════════════════════════════════════

    private void doAdd() {
        if (!validateDetails()) return;
        String cmd = buildPayload("ADD");
        runAsync(cmd, resp -> {
            handleResponse(resp);
            if (resp.startsWith("SUCCESS")) { clearForm(); loadAllStudents(); }
        });
    }

    private void doUpdate() {
        if (!validateDetails()) return;
        String cmd = buildPayload("UPDATE");
        runAsync(cmd, resp -> {
            handleResponse(resp);
            if (resp.startsWith("SUCCESS")) loadAllStudents();
        });
    }

    private void doDelete() {
        String roll = tfRoll.getText().trim();
        if (roll.isEmpty()) {
            warn("Enter a roll number in the form to identify which student to delete.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete student with roll number " + roll + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;

        runAsync("DELETE|" + roll, resp -> {
            handleResponse(resp);
            if (resp.startsWith("SUCCESS")) { clearForm(); loadAllStudents(); }
        });
    }

    private void doSearch() {
        String roll = tfSearch.getText().trim();
        if (roll.isEmpty()) { warn("Enter a roll number in the search box."); return; }

        runAsync("GET|" + roll, resp -> {
            if (resp.startsWith("DATA|")) {
                tableModel.setRowCount(0);
                tableModel.addRow(resp.substring(5).split("\\|"));
                setStatus("Student found: " + roll);
            } else {
                handleResponse(resp);
            }
        });
    }

    private void loadAllStudents() {
        setStatus("Loading…");
        runAsync("GET_ALL", resp -> {
            tableModel.setRowCount(0);
            if (resp.startsWith("DATA|")) {
                String body = resp.substring(5);
                if (!body.isEmpty())
                    for (String row : body.split(";;"))
                        tableModel.addRow(row.split("\\|"));
                setStatus("Loaded " + tableModel.getRowCount() + " student(s).");
            } else {
                handleResponse(resp);
            }
        });
    }

    // ── SwingWorker factory ───────────────────────────────────────────────────
    private void runAsync(String request, java.util.function.Consumer<String> onDone) {
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() { return client.sendRequest(request); }
            @Override protected void done() {
                try { onDone.accept(get()); }
                catch (Exception ex) { setStatus("Error: " + ex.getMessage()); }
            }
        }.execute();
    }

    // ── Misc helpers ──────────────────────────────────────────────────────────
    private String buildPayload(String cmd) {
        return cmd + "|" + tfName.getText().trim()  + "|"
                         + tfRoll.getText().trim()  + "|"
                         + tfDept.getText().trim()  + "|"
                         + tfSem.getText().trim()   + "|"
                         + tfMarks.getText().trim();
    }

    private void populateFormFromRow(int row) {
        tfName .setText(str(row, 1));
        tfRoll .setText(str(row, 2));
        tfDept .setText(str(row, 3));
        tfSem  .setText(str(row, 4));
        tfMarks.setText(str(row, 5));
    }

    private String str(int row, int col) {
        Object v = tableModel.getValueAt(row, col);
        return v == null ? "" : v.toString();
    }

    private void clearForm() {
        tfName.setText(""); tfRoll.setText(""); tfDept.setText("");
        tfSem.setText(""); tfMarks.setText(""); tfSearch.setText("");
        table.clearSelection();
    }

    private boolean validateDetails() {
        JTextField[] fields = {tfName, tfRoll, tfDept, tfSem, tfMarks};
        for (JTextField f : fields)
            if (f.getText().trim().isEmpty()) { warn("All fields are required."); return false; }
        try {
            int    sem   = Integer.parseInt(tfSem.getText().trim());
            double marks = Double.parseDouble(tfMarks.getText().trim());
            if (sem < 1 || sem > 8)     { warn("Semester must be between 1 and 8."); return false; }
            if (marks < 0 || marks > 100){ warn("Marks must be between 0 and 100."); return false; }
        } catch (NumberFormatException e) {
            warn("Semester must be an integer and Marks must be a decimal number.");
            return false;
        }
        return true;
    }

    private void handleResponse(String resp) {
        if (resp.startsWith("SUCCESS|")) {
            String msg = resp.substring(8);
            setStatus("✔ " + msg);
            JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
        } else if (resp.startsWith("ERROR|")) {
            String msg = resp.substring(6);
            setStatus("✘ " + msg);
            JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation", JOptionPane.WARNING_MESSAGE);
    }

    private void setStatus(String msg) {
        SwingUtilities.invokeLater(() -> lblStatus.setText(msg));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Entry Point
    // ══════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        // Use system look-and-feel for a native appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new StudentManagementGUI().setVisible(true));
    }
}
