package inventorysystem.ui;

import inventorysystem.model.AppModule;
import inventorysystem.util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DashboardPanel extends ModulePanel {
    private final JLabel lblItems = valueLabel();
    private final JLabel lblAvailable = valueLabel();
    private final JLabel lblPendingQc = valueLabel();
    private final JLabel lblLowStock = valueLabel();
    private final JLabel lblPendingPos = valueLabel();
    private final DefaultTableModel txnModel = Theme.model(TXN_COLUMNS);

    public DashboardPanel() {
        JPanel cards = new JPanel(new GridLayout(1, 0, 14, 0));
        cards.setOpaque(false);
        cards.add(statCard("Total Items", lblItems));
        cards.add(statCard("Available Stock", lblAvailable));
        cards.add(statCard("Pending QC", lblPendingQc));
        cards.add(statCard("Low Stock", lblLowStock));
        if (Session.getCurrentUser().getRole().can(AppModule.PURCHASE_ORDERS)) {
            cards.add(statCard("Pending POs", lblPendingPos));
        }

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(Theme.heading("Preview"), BorderLayout.NORTH);
        top.add(cards, BorderLayout.CENTER);

        JPanel recent = new JPanel(new BorderLayout(0, 6));
        recent.setOpaque(false);
        recent.add(Theme.heading("Recent Transactions"), BorderLayout.NORTH);
        recent.add(Theme.scroll(transactionTable(txnModel)), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(recent, BorderLayout.CENTER);
    }

    private static JLabel valueLabel() {
        JLabel l = new JLabel("0", SwingConstants.CENTER);
        l.setFont(Theme.BASE.deriveFont(Font.BOLD, 30f));
        l.setForeground(Theme.NAVY);
        return l;
    }

    private JPanel statCard(String title, JLabel value) {
        Theme.RoundedPanel card = new Theme.RoundedPanel(Theme.BG, 24);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(10, 10, 10, 10));
        card.setPreferredSize(new Dimension(150, 95));
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(Theme.BOLD);
        t.setForeground(Theme.HEADER);
        card.add(t, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    @Override
    public void refresh() {
        lblItems.setText(String.valueOf(store.getActiveItems().size()));
        lblAvailable.setText(String.valueOf(store.totalAvailable()));
        lblPendingQc.setText(String.valueOf(store.totalPendingQc()));
        lblLowStock.setText(String.valueOf(store.getLowStockItems().size()));
        lblPendingPos.setText(String.valueOf(store.countPendingPurchaseOrders()));
        fillTransactions(txnModel, store.getRecentTransactions(8));
    }
}
