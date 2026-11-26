package inventorysystem.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Collections;
import java.util.List;

public final class Theme {
    public static final Color SIDEBAR = new Color(0x0F66A6);
    public static final Color HEADER = new Color(0x1E83C8);
    public static final Color BG = new Color(0xF1E6D4);
    public static final Color CARD = new Color(0xCCDDE8);
    public static final Color NAVY = new Color(0x0A2F8F);
    public static final Color FIELD = new Color(0xE8E4E3);
    public static final Color TABLE_HEAD = new Color(0x8D9DAB);
    public static final Color NAV_ACTIVE = new Color(0xCFE0EC);
    public static final Color BUTTON = new Color(0x1E83C8);
    private static final Color GRID = new Color(0x333333);

    public static final Font BASE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BOLD = BASE.deriveFont(Font.BOLD);

    private Theme() { }

    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        for (Object key : Collections.list(UIManager.getDefaults().keys())) {
            if (UIManager.get(key) instanceof FontUIResource) {
                UIManager.put(key, new FontUIResource(BASE));
            }
        }
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BOLD);
        l.setForeground(NAVY);
        return l;
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BASE.deriveFont(Font.BOLD, 16f));
        l.setForeground(NAVY);
        return l;
    }

    public static JTextField field(int columns) {
        JTextField f = new JTextField(columns);
        styleInput(f);
        return f;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField f = new JPasswordField(columns);
        styleInput(f);
        return f;
    }

    private static void styleInput(JComponent c) {
        c.setBackground(FIELD);
        c.setForeground(Color.BLACK);
        c.setBorder(BorderFactory.createCompoundBorder(new LineBorder(NAVY, 1, true), new EmptyBorder(3, 6, 3, 6)));
    }

    @SafeVarargs
    public static <T> JComboBox<T> combo(T... items) {
        JComboBox<T> c = new JComboBox<>();
        c.addItem(null);
        for (T item : items) {
            c.addItem(item);
        }
        c.setSelectedIndex(0);
        c.setBackground(FIELD);
        c.setForeground(Color.BLACK);
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                return super.getListCellRendererComponent(list, value == null ? "-- Select --" : value,
                        index, selected, focus);
            }
        });
        return c;
    }

    public static <T> void fill(JComboBox<T> combo, List<T> values) {
        Object selected = combo.getSelectedItem();
        combo.removeAllItems();
        combo.addItem(null);
        for (T v : values) {
            combo.addItem(v);
        }
        combo.setSelectedIndex(0);
        if (selected != null && values.contains(selected)) {
            combo.setSelectedItem(selected);
        }
    }

    public static JButton button(String text) {
        return new FlatButton(text);
    }

    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(26);
        t.setGridColor(GRID);
        t.setShowGrid(true);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setSelectionBackground(new Color(0xBBD6EC));
        t.setSelectionForeground(Color.BLACK);
        t.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        t.setDefaultRenderer(Object.class, center);

        DefaultTableCellRenderer head = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean sel,
                                                           boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, col);
                l.setBackground(TABLE_HEAD);
                l.setForeground(Color.BLACK);
                l.setFont(BOLD);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setBorder(new LineBorder(GRID));
                return l;
            }
        };
        t.getTableHeader().setDefaultRenderer(head);
        return t;
    }

    public static JTable widths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        return table;
    }

    public static JScrollPane scroll(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBorder(new LineBorder(NAVY));
        return sp;
    }

    public static JPanel formPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        return p;
    }

    public static void addRow(JPanel p, int row, int col, String text, JComponent field) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = row;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(4, 8, 4, 8);
        g.gridx = col * 2;
        g.weightx = 0;
        g.fill = GridBagConstraints.NONE;
        p.add(label(text), g);
        g.gridx = col * 2 + 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(field, g);
    }

    public static void addRow(JPanel p, int row, String text, JComponent field) {
        addRow(p, row, 0, text, field);
    }

    public static JPanel buttonColumn(JButton... buttons) {
        JPanel stack = new JPanel(new GridLayout(0, 1, 0, 8));
        stack.setOpaque(false);
        for (JButton b : buttons) {
            stack.add(b);
        }
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setPreferredSize(new Dimension(150, 0));
        wrap.add(stack, BorderLayout.NORTH);
        return wrap;
    }

    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static class RoundedPanel extends JPanel {
        private final Color fill;
        private final int arc;

        public RoundedPanel(Color fill, int arc) {
            this.fill = fill;
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.setColor(NAVY);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class FlatButton extends JButton {
        FlatButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setForeground(Color.WHITE);
            setFont(BOLD);
            setBorder(new EmptyBorder(7, 16, 7, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = BUTTON;
            if (!isEnabled()) {
                c = new Color(0x9AA9B5);
            } else if (getModel().isPressed()) {
                c = BUTTON.darker().darker();
            } else if (getModel().isRollover()) {
                c = BUTTON.darker();
            }
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(NAVY);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
