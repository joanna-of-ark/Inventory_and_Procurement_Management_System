package inventorysystem.ui;

import inventorysystem.model.Item;
import inventorysystem.model.PurchaseOrder;
import inventorysystem.model.QualityCheck;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ReportsPanel extends ModulePanel {
    private final DefaultTableModel lowModel = Theme.model("SKU", "Item", "Available", "Reorder Level");
    private final DefaultTableModel stockModel = Theme.model("SKU", "Item", "Category", "Available", "Pending QC",
            "On-Hand", "Reorder Level", "Status");
    private final DefaultTableModel qcModel = Theme.model("QC ID", "Item", "PO Ref", "Qty Waiting for QC");

    public ReportsPanel() {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        addSection(grid, 0, 0.25, section("LOW STOCKS", lowModel));
        addSection(grid, 1, 0.50, section("CURRENT STOCK REPORT", stockModel));
        addSection(grid, 2, 0.25, section("WAITING FOR QUALITY CHECK", qcModel));
        add(grid, BorderLayout.CENTER);
    }

    private void addSection(JPanel grid, int row, double weight, JPanel section) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = row;
        g.weightx = 1;
        g.weighty = weight;
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(0, 0, 10, 0);
        grid.add(section, g);
    }

    private JPanel section(String title, DefaultTableModel model) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(Theme.heading(title), BorderLayout.NORTH);
        p.add(Theme.scroll(Theme.table(model)), BorderLayout.CENTER);
        return p;
    }

    @Override
    public void refresh() {
        lowModel.setRowCount(0);
        for (Item i : store.getLowStockItems()) {
            lowModel.addRow(new Object[]{i.getSku(), i.getName(), i.getQtyAvailable(), i.getReorderLevel()});
        }

        stockModel.setRowCount(0);
        for (Item i : store.getItems()) {
            String status = !i.isActive() ? "Inactive" : (i.isLowStock() ? "Low Stock" : "OK");
            stockModel.addRow(new Object[]{i.getSku(), i.getName(), store.categoryName(i.getCategoryId()),
                    i.getQtyAvailable(), i.getQtyPendingQc(), i.getOnHand(), i.getReorderLevel(), status});
        }

        qcModel.setRowCount(0);
        for (QualityCheck q : store.getPendingQualityChecks()) {
            String po = q.getReferencePoId() == null ? "Manual" : PurchaseOrder.formatCode(q.getReferencePoId());
            qcModel.addRow(new Object[]{q.getQcId(), store.itemName(q.getItemId()), po, q.getQtyReceived()});
        }
    }
}
