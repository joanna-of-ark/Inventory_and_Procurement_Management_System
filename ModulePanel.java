package inventorysystem.ui;

import inventorysystem.data.Store;
import inventorysystem.model.StockTransaction;
import inventorysystem.util.Formats;
import inventorysystem.util.Session;
import inventorysystem.util.ValidationException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public abstract class ModulePanel extends JPanel {
    protected static final String[] TXN_COLUMNS = {"Item", "Created By", "Type", "Quantity", "Date & Time", "Remarks"};

    protected final Store store = Store.get();

    protected ModulePanel() {
        super(new BorderLayout(0, 10));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(12, 14, 12, 14));
    }

    public abstract void refresh();

    protected int currentUserId() {
        return Session.getCurrentUser().getUserId();
    }

    protected void run(Runnable action) {
        try {
            action.run();
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        }
    }

    protected void requireSelection(boolean selected, String what) {
        if (!selected) {
            throw new ValidationException("Select " + what + " from the table first.");
        }
    }

    protected JTable transactionTable(DefaultTableModel model) {
        JTable t = Theme.table(model);
        int[] widths = {170, 110, 100, 70, 140, 280};
        for (int i = 0; i < widths.length; i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        return t;
    }

    protected void fillTransactions(DefaultTableModel model, List<StockTransaction> list) {
        model.setRowCount(0);
        for (StockTransaction t : list) {
            model.addRow(new Object[]{
                    store.itemName(t.getItemId()), store.userName(t.getUserId()), t.getType().toString(),
                    t.getQuantity(), Formats.dateTime(t.getDateTime()), t.getRemarks()});
        }
    }
}
