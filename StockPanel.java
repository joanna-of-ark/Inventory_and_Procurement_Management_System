package inventorysystem.ui;

import inventorysystem.model.Item;
import inventorysystem.model.QualityCheck;
import inventorysystem.model.PurchaseOrder;
import inventorysystem.util.ValidationException;
import inventorysystem.util.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class StockPanel extends ModulePanel {
    private final JComboBox<Item> cmbInItem = Theme.combo();
    private final JTextField txtInQty = Theme.field(14);
    private final JTextField txtInRemarks = Theme.field(14);

    private final DefaultTableModel qcModel = Theme.model("QC ID", "Item", "PO Ref", "Qty Received");
    private final JTable qcTable = Theme.table(qcModel);
    private final JTextField txtPassed = Theme.field(6);
    private final JTextField txtRejected = Theme.field(6);
    private final JComboBox<String> cmbReason = Theme.combo("Damaged", "Wrong item", "Returned to supplier");
    private List<QualityCheck> shownQc = new ArrayList<>();

    private final JComboBox<Item> cmbOutItem = Theme.combo();
    private final JLabel lblAvailable = new JLabel(" ");
    private final JTextField txtOutQty = Theme.field(14);
    private final JTextField txtOutRemarks = Theme.field(14);

    private final DefaultTableModel txnModel = Theme.model(TXN_COLUMNS);

    public StockPanel() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Stock-In", buildStockInTab());
        tabs.addTab("Quality Check", buildQualityCheckTab());
        tabs.addTab("Stock-Out", buildStockOutTab());
        tabs.setPreferredSize(new Dimension(0, 300));

        JPanel history = new JPanel(new BorderLayout(0, 6));
        history.setOpaque(false);
        history.add(Theme.heading("Transaction History"), BorderLayout.NORTH);
        history.add(Theme.scroll(transactionTable(txnModel)), BorderLayout.CENTER);

        add(tabs, BorderLayout.NORTH);
        add(history, BorderLayout.CENTER);
    }

    private JPanel tabPanel() {
        JPanel p = new JPanel(new BorderLayout(20, 8));
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        return p;
    }

    private JLabel note(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Theme.NAVY);
        l.setBorder(new EmptyBorder(4, 8, 0, 0));
        l.setVerticalAlignment(SwingConstants.TOP);
        return l;
    }

    private JPanel buildStockInTab() {
        JPanel tab = tabPanel();
        JPanel form = Theme.formPanel();
        Theme.addRow(form, 0, "Item:", cmbInItem);
        Theme.addRow(form, 1, "Quantity:", txtInQty);
        Theme.addRow(form, 2, "Remarks:", txtInRemarks);

        JButton btnSave = Theme.button("Save Stock-In");
        JButton btnClear = Theme.button("Clear");
        btnSave.addActionListener(e -> run(this::saveStockIn));
        btnClear.addActionListener(e -> {
            txtInQty.setText("");
            txtInRemarks.setText("");
        });

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(form, BorderLayout.NORTH);
        tab.add(top, BorderLayout.CENTER);
        tab.add(Theme.buttonColumn(btnSave, btnClear), BorderLayout.EAST);
        return tab;
    }

    private void saveStockIn() {
        Item item = (Item) cmbInItem.getSelectedItem();
        if (item == null) throw new ValidationException("Select an item.");
        int qty = Validator.parsePositiveInt(txtInQty.getText(), "Quantity");
        String remarks = Validator.requireText(txtInRemarks.getText(), "Remarks");
        store.stockIn(item.getItemId(), qty, currentUserId(), remarks);
        txtInQty.setText("");
        txtInRemarks.setText("");
        refresh();
        Theme.info(this, "Stock-in saved. " + qty + " unit(s) are waiting in Pending QC.");
    }

    private JPanel buildQualityCheckTab() {
        JPanel tab = tabPanel();
        tab.add(Theme.scroll(qcTable), BorderLayout.CENTER);

        qcTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = qcTable.getSelectedRow();
            if (row < 0 || row >= shownQc.size()) return;
            txtPassed.setText(String.valueOf(shownQc.get(row).getQtyReceived()));
            txtRejected.setText("0");
        });

        JButton btnRecord = Theme.button("Record Quality Check");
        btnRecord.addActionListener(e -> run(this::recordQc));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row.setOpaque(false);
        row.add(Theme.label("Qty Passed:"));
        row.add(txtPassed);
        row.add(Theme.label("Qty Rejected:"));
        row.add(txtRejected);
        row.add(Theme.label("Reject Reason:"));
        row.add(cmbReason);
        row.add(btnRecord);

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(row, BorderLayout.NORTH);
        tab.add(south, BorderLayout.SOUTH);
        return tab;
    }

    private void recordQc() {
        int row = qcTable.getSelectedRow();
        requireSelection(row >= 0 && row < shownQc.size(), "a pending quality check");
        int passed = Validator.parseNonNegativeInt(txtPassed.getText(), "Qty Passed");
        int rejected = Validator.parseNonNegativeInt(txtRejected.getText(), "Qty Rejected");
        String reason = rejected > 0 ? (String) cmbReason.getSelectedItem() : "";
        store.recordQualityCheck(shownQc.get(row).getQcId(), passed, rejected, reason, currentUserId());
        txtPassed.setText("");
        txtRejected.setText("");
        refresh();
        Theme.info(this, "Quality check recorded: " + passed + " passed, " + rejected + " rejected.");
    }

    private JPanel buildStockOutTab() {
        JPanel tab = tabPanel();
        JPanel form = Theme.formPanel();
        lblAvailable.setForeground(Theme.NAVY);
        Theme.addRow(form, 0, "Item:", cmbOutItem);
        Theme.addRow(form, 1, "Stock:", lblAvailable);
        Theme.addRow(form, 2, "Quantity:", txtOutQty);
        Theme.addRow(form, 3, "Issued to:", txtOutRemarks);

        cmbOutItem.addActionListener(e -> updateAvailableLabel());

        JButton btnSave = Theme.button("Save Stock-Out");
        JButton btnClear = Theme.button("Clear");
        btnSave.addActionListener(e -> run(this::saveStockOut));
        btnClear.addActionListener(e -> {
            txtOutQty.setText("");
            txtOutRemarks.setText("");
        });

        tab.add(form, BorderLayout.CENTER);
        tab.add(Theme.buttonColumn(btnSave, btnClear), BorderLayout.EAST);
        return tab;
    }

    private void updateAvailableLabel() {
        Item item = (Item) cmbOutItem.getSelectedItem();
        lblAvailable.setText(item == null ? " " : "Available: " + item.getQtyAvailable()
                + "    |    Pending QC: " + item.getQtyPendingQc() + " (cannot be issued)");
    }

    private void saveStockOut() {
        Item item = (Item) cmbOutItem.getSelectedItem();
        if (item == null) throw new ValidationException("Select an item.");
        int qty = Validator.parsePositiveInt(txtOutQty.getText(), "Quantity");
        String issuedTo = Validator.requireText(txtOutRemarks.getText(), "Issued to (department / office)");
        store.stockOut(item.getItemId(), qty, currentUserId(), "Issued to " + issuedTo);
        txtOutQty.setText("");
        txtOutRemarks.setText("");
        refresh();
        String msg = "Stock-out saved.";
        if (item.isLowStock()) {
            msg += "\nWARNING: " + item.getName() + " is now at or below its reorder level (" + item.getReorderLevel() + ").";
        }
        Theme.info(this, msg);
    }

    @Override
    public void refresh() {
        List<Item> active = store.getActiveItems();
        Theme.fill(cmbInItem, active);
        Theme.fill(cmbOutItem, active);
        updateAvailableLabel();

        shownQc = new ArrayList<>(store.getPendingQualityChecks());
        qcModel.setRowCount(0);
        for (QualityCheck q : shownQc) {
            String po = q.getReferencePoId() == null ? "Manual" : PurchaseOrder.formatCode(q.getReferencePoId());
            qcModel.addRow(new Object[]{q.getQcId(), store.itemName(q.getItemId()), po, q.getQtyReceived()});
        }
        fillTransactions(txnModel, store.getTransactions());
    }
}
