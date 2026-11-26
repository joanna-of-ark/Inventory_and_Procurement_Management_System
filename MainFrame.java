package inventorysystem.ui;

import inventorysystem.data.Store;
import inventorysystem.model.AppModule;
import inventorysystem.model.User;
import inventorysystem.util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final User user = Session.getCurrentUser();
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel lblHeader = new JLabel();
    private final Map<AppModule, ModulePanel> panels = new EnumMap<>(AppModule.class);
    private final Map<AppModule, NavButton> navButtons = new EnumMap<>(AppModule.class);

    public MainFrame() {
        super("School Supplies Inventory System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 740);
        setMinimumSize(new Dimension(1050, 660));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainArea(), BorderLayout.CENTER);
        showModule(AppModule.DASHBOARD);
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Theme.SIDEBAR);
        side.setBorder(new EmptyBorder(16, 12, 16, 12));
        side.setPreferredSize(new Dimension(230, 0));

        JLabel brand = new JLabel("<html>SCHOOL SUPPLIES<br>INVENTORY<br>SYSTEM</html>");
        brand.setFont(new Font("Impact", Font.PLAIN, 19));
        brand.setForeground(Theme.BG);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(brand);
        side.add(Box.createVerticalStrut(10));

        JLabel who = new JLabel("<html>" + user.getUsername() + "<br><i>" + user.getRole().getLabel() + "</i></html>");
        who.setForeground(Color.WHITE);
        who.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(who);
        side.add(Box.createVerticalStrut(22));

        for (AppModule module : user.getRole().getModules()) {
            NavButton b = new NavButton(module.getLabel());
            b.addActionListener(e -> showModule(module));
            navButtons.put(module, b);
            side.add(b);
            side.add(Box.createVerticalStrut(4));
        }

        side.add(Box.createVerticalGlue());
        NavButton logout = new NavButton("Logout  >");
        logout.addActionListener(e -> logout());
        side.add(logout);
        return side;
    }

    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.HEADER);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));
        lblHeader.setFont(new Font("Impact", Font.PLAIN, 28));
        lblHeader.setForeground(Theme.BG);
        header.add(lblHeader, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setBackground(Theme.HEADER);
        footer.setPreferredSize(new Dimension(0, 14));
        footer.setBorder(new LineBorder(Theme.NAVY));

        content.setBackground(Theme.BG);
        main.add(header, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
        main.add(footer, BorderLayout.SOUTH);
        return main;
    }

    private ModulePanel createPanel(AppModule module) {
        switch (module) {
            case DASHBOARD:      return new DashboardPanel();
            case USERS:          return new UsersPanel();
            case ITEMS:          return new ItemsPanel();
            case SUPPLIERS:      return new SuppliersPanel();
            case PURCHASE_ORDERS: return new PurchaseOrdersPanel();
            case STOCK:          return new StockPanel();
            case ALERTS_REPORTS: return new ReportsPanel();
            default: throw new IllegalStateException("No screen for " + module);
        }
    }

    private void showModule(AppModule module) {
        if (!panels.containsKey(module)) {
            ModulePanel panel = createPanel(module);
            panels.put(module, panel);
            content.add(panel, module.name());
        }
        panels.get(module).refresh();
        cards.show(content, module.name());
        lblHeader.setText(module.getTitle());
        for (Map.Entry<AppModule, NavButton> e : navButtons.entrySet()) {
            e.getValue().setCurrent(e.getKey() == module);
        }
        updateLowStockBadge();
    }

    private void updateLowStockBadge() {
        NavButton b = navButtons.get(AppModule.ALERTS_REPORTS);
        if (b != null) {
            int n = Store.get().getLowStockItems().size();
            b.setText(AppModule.ALERTS_REPORTS.getLabel() + (n > 0 ? "  (" + n + ")" : ""));
        }
    }

    private void logout() {
        if (Theme.confirm(this, "Log out of the system?")) {
            Session.logout();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    private static class NavButton extends JButton {
        private boolean selected;

        NavButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(Theme.BOLD);
            setForeground(Color.WHITE);
            setBorder(new EmptyBorder(9, 12, 9, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        }

        void setCurrent(boolean selected) {
            this.selected = selected;
            setForeground(selected ? Theme.NAVY : Color.WHITE);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected) {
                g2.setColor(Theme.NAV_ACTIVE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 45));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
