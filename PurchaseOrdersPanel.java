package inventorysystem.ui;

import inventorysystem.model.Item;
import inventorysystem.model.PoLine;
import inventorysystem.model.PoStatus;
import inventorysystem.model.PurchaseOrder;
import inventorysystem.model.Supplier;
import inventorysystem.util.Formats;
import inventorysystem.util.ValidationException;
import inventorysystem.util.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrdersPanel extends ModulePanel {
    // ----- new PO builder
    private final JComboBox<Supplier> cmbSupplier = Theme.combo();
    private final JComboBox<Item> cmbItem = Theme.combo();
    private final JTextField txtQty = Theme.field(10);
    private final JTextField txtUnitCost = Theme.field(10);
    private final DefaultTableModel draftModel = Theme.model("Item", "Qty Ordered", "Unit Cost (\u20B1)", "Amount (\u20B1)");
    private final JTable draftTable = Theme.table(draftModel);
    private final JLabel lblTotal = new JLabel("Total Amount: " + Formats.money(0));
    private final List<PoLine> draft = new ArrayList<>();

    // ----- existing POs
    private final DefaultTableModel poModel = Theme.model("PO No.", "Supplier", "Created By", "Date Created", "Status", "Total (\u20B1)");
    private final JTable poTable = Theme.widths(Theme.table(poModel), 70, 170, 100, 130, 80, 100);
    private final DefaultTableModel lineModel = Theme.model("Item", "Qty Ordered", "Unit Cost (\u20B1)", "Amount (\u20B1)");
    private List<PurchaseOrder> shownPos = new ArrayList<>();

    public PurchaseOrdersPanel() {
        JPanel center = new JPanel(new GridLayout(2, 1, 0, 12));
        center.setOpaque(false);
        center.add(buildBuilder());
        center.add(buildPoList());
        add(center, BorderLayout.CENTER);
    }

    // =========================================================================== new PO

    private JPanel buildBuilder() {
        JPanel form = Theme.formPanel();
        Theme.addRow(form, 0, 0, "Supplier:", cmbSupplier);
        Theme.addRow(form, 0, 1, "Item:", cmbItem);
        Theme.addRow(form, 1, 0, "Qty Ordered:", txtQty);
        Theme.addRow(form, 1, 1, "Unit Cost (\u20B1):", txtUnitCost);

        cmbItem.addActionListener(e -> {
            Item item = (Item) cmbItem.getSelectedItem();
            txtUnitCost.setText(item == null ? "" : String.format("%.2f", item.getUnitPrice()));
        });

        JButton btnAddLine = Theme.button("Add Item");
        JButton btnRemove = Theme.button("Remove Selected");
        JButton btnClear = Theme.button("Clear List");
        btnAddLine.addActionListener(e -> run(this::addLine));
        btnRemove.addActionListener(e -> run(this::removeLine));
        btnClear.addActionListener(e -> {
            draft.clear();
            reloadDraft();
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttons.setOpaque(false);
        buttons.add(btnAddLine);
        buttons.add(btnRemove);
        buttons.add(btnClear);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.heading("New Purchase Order"), BorderLayout.NORTH);
        head.add(form, BorderLayout.CENTER);
        head.add(buttons, BorderLayout.SOUTH);

        lblTotal.setFont(Theme.BASE.deriveFont(Font.BOLD, 15f));
        lblTotal.setForeground(Theme.NAVY);
        JButton btnCreate = Theme.button("Create Purchase Order");
        btnCreate.addActionListener(e -> run(this::createPo));
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 4));
        foot.setOpaque(false);
        foot.add(lblTotal);
        foot.add(btnCreate);

        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(head, BorderLayout.NORTH);
        p.add(Theme.scroll(draftTable), BorderLayout.CENTER);
        p.add(foot, BorderLayout.SOUTH);
        return p;
    }

    private void addLine() {
        Item item = (Item) cmbItem.getSelectedItem();
        if (item == null) throw new ValidationException("Select an item.");
        int qty = Validator.parsePositiveInt(txtQty.getText(), "Qty Ordered");
        double cost = Validator.parseNonNegativeDouble(txtUnitCost.getText(), "Unit Cost");
        for (PoLine l : draft) {
            if (l.getItemId() == item.getItemId()) {
                throw new ValidationException("This item is already in the list. Remove it first to change it.");
            }
        }
        draft.add(new PoLine(item.getItemId(), qty, cost));
        txtQty.setText("");
        reloadDraft();
    }

    private void removeLine() {
        int row = draftTable.getSelectedRow();
        requireSelection(row >= 0, "a line");
        draft.remove(row);
        reloadDraft();
    }

    private void createPo() {
        Supplier supplier = (Supplier) cmbSupplier.getSelectedItem();
        if (supplier == null) throw new ValidationException("Select a supplier.");
        PurchaseOrder po = store.createPurchaseOrder(supplier.getSupplierId(), draft, currentUserId());
        draft.clear();
        reloadDraft();
        refresh();
        Theme.info(this, po.getCode() + " created with status Pending.");
    }

    private void reloadDraft() {
        draftModel.setRowCount(0);
        double total = 0;
        for (PoLine l : draft) {
            draftModel.addRow(new Object[]{store.itemName(l.getItemId()), l.getQtyOrdered(),
                    Formats.money(l.getUnitCost()), Formats.money(l.getAmount())});
            total += l.getAmount();
        }
        lblTotal.setText("Total Amount: " + Formats.money(total));
    }

    private JPanel buildPoList() {
        poTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelectedPoLines();
        });
        JTable lineTable = Theme.table(lineModel);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, Theme.scroll(poTable), Theme.scroll(lineTable));
        split.setResizeWeight(0.7);
        split.setBorder(null);
        split.setOpaque(false);

        JButton btnReceive = Theme.button("Receive");
        JButton btnCancel = Theme.button("Cancel PO");
        btnReceive.addActionListener(e -> run(this::receivePo));
        btnCancel.addActionListener(e -> run(this::cancelPo));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        buttons.setOpaque(false);
        buttons.add(btnReceive);
        buttons.add(btnCancel);

        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(Theme.heading("Purchase Orders  (select one to see its items)"), BorderLayout.NORTH);
        p.add(split, BorderLayout.CENTER);
        p.add(buttons, BorderLayout.SOUTH);
        return p;
    }

    private PurchaseOrder selectedPo() {
        int row = poTable.getSelectedRow();
        requireSelection(row >= 0 && row < shownPos.size(), "a purchase order");
        return shownPos.get(row);
    }

    private void receivePo() {
        PurchaseOrder po = selectedPo();
        if (po.getStatus() != PoStatus.PENDING) {
            throw new ValidationException(po.getCode() + " is already " + po.getStatus() + ".");
        }
        if (Theme.confirm(this, "Mark " + po.getCode() + " as Received?\nThe stock goes to Pending QC until Inventory Staff checks it.")) {
            store.receivePurchaseOrder(po.getPoId(), currentUserId());
            refresh();
            Theme.info(this, po.getCode() + " received. Stock is now in Pending QC.");
        }
    }

    private void cancelPo() {
        PurchaseOrder po = selectedPo();
        if (Theme.confirm(this, "Cancel " + po.getCode() + "?")) {
            store.cancelPurchaseOrder(po.getPoId());
            refresh();
        }
    }

    private void showSelectedPoLines() {
        lineModel.setRowCount(0);
        int row = poTable.getSelectedRow();
        if (row < 0 || row >= shownPos.size()) return;
        for (PoLine l : shownPos.get(row).getLines()) {
            lineModel.addRow(new Object[]{store.itemName(l.getItemId()), l.getQtyOrdered(),
                    Formats.money(l.getUnitCost()), Formats.money(l.getAmount())});
        }
    }

    @Override
    public void refresh() {
        Theme.fill(cmbSupplier, store.getActiveSuppliers());
        Theme.fill(cmbItem, store.getActiveItems());

        shownPos = new ArrayList<>(store.getPurchaseOrders());
        poModel.setRowCount(0);
        for (PurchaseOrder po : shownPos) {
            poModel.addRow(new Object[]{po.getCode(), store.supplierName(po.getSupplierId()),
                    store.userName(po.getCreatedBy()), Formats.dateTime(po.getDateCreated()),
                    po.getStatus().toString(), Formats.money(po.getTotal())});
        }
        lineModel.setRowCount(0);
    }
}
