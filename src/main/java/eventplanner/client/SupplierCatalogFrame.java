package eventplanner.client;

import dto.Supplier;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/** Supplier list/edit GUI. Network requests run off the Swing event thread. */
public final class SupplierCatalogFrame extends JFrame {
    private final SupplierGateway gateway;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Supplier", "Service Type", "Phone", "Email"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable supplierTable = new JTable(tableModel);
    private final JTextField phoneField = new JTextField(20);
    private final JTextField emailField = new JTextField(26);
    private final JButton refreshButton = new JButton("Refresh list");
    private final JButton updateButton = new JButton("Update contact details");
    private final JLabel statusLabel = new JLabel("Choose a supplier to edit.");
    private Integer selectedSupplierId;
    private boolean busy;

    public SupplierCatalogFrame(SupplierGateway gateway) {
        super("EventPlanner - Supplier Management (OCSF Client)");
        this.gateway = gateway;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 560);
        setMinimumSize(new Dimension(800, 450));
        setLocationRelativeTo(null);
        buildUI();
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) {
                gateway.shutdown();
            }
        });
        loadSuppliers(null);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        setContentPane(root);

        JLabel heading = new JLabel("Suppliers");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        JPanel top = new JPanel(new BorderLayout());
        top.add(heading, BorderLayout.WEST);
        top.add(refreshButton, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        supplierTable.setRowHeight(29);
        supplierTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        supplierTable.setAutoCreateRowSorter(true);
        supplierTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        supplierTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        supplierTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        supplierTable.getColumnModel().getColumn(3).setPreferredWidth(140);
        supplierTable.getColumnModel().getColumn(4).setPreferredWidth(240);
        root.add(new JScrollPane(supplierTable), BorderLayout.CENTER);

        JPanel editPanel = new JPanel(new GridBagLayout());
        editPanel.setBorder(BorderFactory.createTitledBorder("Selected supplier contact details"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 7, 7, 7);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = 0; c.gridx = 0;
        editPanel.add(new JLabel("Phone:"), c);
        c.gridx = 1; c.weightx = 1;
        editPanel.add(phoneField, c);
        c.gridy = 1; c.gridx = 0; c.weightx = 0;
        editPanel.add(new JLabel("Email:"), c);
        c.gridx = 1; c.weightx = 1;
        editPanel.add(emailField, c);
        c.gridy = 2; c.gridx = 0; c.gridwidth = 2; c.weightx = 0;
        editPanel.add(updateButton, c);
        c.gridy = 3;
        editPanel.add(statusLabel, c);
        root.add(editPanel, BorderLayout.SOUTH);

        setEditingEnabled(false);
        supplierTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateSelectedSupplier();
        });
        refreshButton.addActionListener(e -> loadSuppliers(null));
        updateButton.addActionListener(e -> saveSelection());
    }

    private void setEditingEnabled(boolean enabled) {
        phoneField.setEnabled(enabled && !busy);
        emailField.setEnabled(enabled && !busy);
        updateButton.setEnabled(enabled && !busy);
    }

    private void setBusy(boolean value) {
        busy = value;
        refreshButton.setEnabled(!busy);
        supplierTable.setEnabled(!busy);
        setEditingEnabled(selectedSupplierId != null);
    }

    private void populateSelectedSupplier() {
        int viewRow = supplierTable.getSelectedRow();
        if (viewRow < 0) {
            selectedSupplierId = null;
            phoneField.setText("");
            emailField.setText("");
            setEditingEnabled(false);
            return;
        }
        int modelRow = supplierTable.convertRowIndexToModel(viewRow);
        selectedSupplierId = (Integer) tableModel.getValueAt(modelRow, 0);
        phoneField.setText((String) tableModel.getValueAt(modelRow, 3));
        emailField.setText((String) tableModel.getValueAt(modelRow, 4));
        setEditingEnabled(true);
        statusLabel.setText("Editing supplier #" + selectedSupplierId);
    }

    private void loadSuppliers(Integer reselectId) {
        if (busy) return;
        setBusy(true);
        statusLabel.setText("Loading suppliers from server...");
        new SwingWorker<List<Supplier>, Void>() {
            @Override protected List<Supplier> doInBackground() throws Exception {
                return gateway.fetchSuppliers();
            }
            @Override protected void done() {
                try {
                    List<Supplier> suppliers = get();
                    selectedSupplierId = null;
                    supplierTable.clearSelection();
                    tableModel.setRowCount(0);
                    for (Supplier supplier : suppliers) {
                        tableModel.addRow(new Object[]{
                                supplier.getSupplierId(), supplier.getName(),
                                supplier.getServiceType(), supplier.getPhone(), supplier.getEmail()});
                    }
                    if (reselectId != null) {
                        for (int row = 0; row < tableModel.getRowCount(); row++) {
                            if (reselectId.equals(tableModel.getValueAt(row, 0))) {
                                int view = supplierTable.convertRowIndexToView(row);
                                supplierTable.setRowSelectionInterval(view, view);
                                break;
                            }
                        }
                    }
                    statusLabel.setText("Loaded " + suppliers.size() + " suppliers from server.");
                } catch (Exception e) {
                    statusLabel.setText("Load failed: " + rootMessage(e));
                    JOptionPane.showMessageDialog(SupplierCatalogFrame.this,
                            "Could not load suppliers: " + rootMessage(e),
                            "Connection error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    setBusy(false);
                }
            }
        }.execute();
    }

    private void saveSelection() {
        if (busy || selectedSupplierId == null) return;
        int id = selectedSupplierId;
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        if (phone.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Phone and email are required.");
            return;
        }
        if (!phone.matches("0[0-9]{8,9}")) {
            JOptionPane.showMessageDialog(this,
                    "Phone must begin with 0 and contain 9 or 10 digits, without spaces or hyphens.");
            return;
        }
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            JOptionPane.showMessageDialog(this, "Enter a valid email address.");
            return;
        }
        setBusy(true);
        statusLabel.setText("Sending UPDATE_SUPPLIER_CONTACT...");
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                gateway.updateContact(id, phone, email);
                return null;
            }
            @Override protected void done() {
                setBusy(false);
                try {
                    get(); // We only reach here after the server has replied UPDATE_SUCCESS.
                    loadSuppliers(id); // Automatically send GET_SUPPLIERS after success.
                } catch (Exception e) {
                    statusLabel.setText("Update failed: " + rootMessage(e));
                    JOptionPane.showMessageDialog(SupplierCatalogFrame.this,
                            "Update failed: " + rootMessage(e),
                            "Update error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private static String rootMessage(Throwable e) {
        Throwable root = e;
        while (root.getCause() != null) root = root.getCause();
        return root.getMessage() == null ? root.getClass().getSimpleName() : root.getMessage();
    }
}
