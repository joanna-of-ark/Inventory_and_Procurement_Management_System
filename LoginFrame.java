package inventorysystem.ui;

import inventorysystem.data.Store;
import inventorysystem.model.User;
import inventorysystem.util.Session;
import inventorysystem.util.ValidationException;
import inventorysystem.util.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.Optional;

public class LoginFrame extends JFrame {
    private final JTextField txtUsername = Theme.field(16);
    private final JPasswordField txtPassword = Theme.passwordField(16);
    private final JCheckBox chkShow = new JCheckBox("Show Password");
    private final char defaultEcho = txtPassword.getEchoChar();
    private JButton loginButton;

    public LoginFrame() {
        super("School Supplies Inventory System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.add(strip(54), BorderLayout.NORTH);
        root.add(strip(30), BorderLayout.SOUTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        setContentPane(root);

        setSize(900, 520);
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(loginButton);
    }

    private JPanel strip(int height) {
        JPanel p = new JPanel();
        p.setBackground(Theme.HEADER);
        p.setPreferredSize(new Dimension(0, height));
        p.setBorder(new LineBorder(Theme.NAVY));
        return p;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(Theme.BG);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.insets = new Insets(0, 0, 0, 50);
        center.add(buildCard(), g);
        g.gridx = 1;
        g.insets = new Insets(0, 0, 0, 0);
        center.add(buildBranding(), g);
        return center;
    }

    private JPanel buildCard() {
        Theme.RoundedPanel card = new Theme.RoundedPanel(Theme.CARD, 28);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(22, 28, 22, 28));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);

        JLabel title = new JLabel("Login to your account");
        title.setFont(Theme.BASE.deriveFont(Font.BOLD, 21f));
        title.setForeground(Theme.NAVY);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; g.insets = new Insets(0, 6, 14, 6);
        card.add(title, g);

        g.gridwidth = 1; g.insets = new Insets(6, 6, 6, 6); g.anchor = GridBagConstraints.WEST;
        g.gridy = 1; g.gridx = 0;
        card.add(Theme.label("Username:"), g);
        g.gridx = 1;
        card.add(txtUsername, g);

        g.gridy = 2; g.gridx = 0;
        card.add(Theme.label("Password:"), g);
        g.gridx = 1;
        card.add(txtPassword, g);

        chkShow.setOpaque(false);
        chkShow.setForeground(Color.BLACK);
        chkShow.setFocusPainted(false);
        chkShow.addActionListener(e -> txtPassword.setEchoChar(chkShow.isSelected() ? (char) 0 : defaultEcho));
        g.gridy = 3; g.gridx = 1;
        card.add(chkShow, g);

        loginButton = Theme.button("LOGIN");
        loginButton.addActionListener(e -> doLogin());
        g.gridy = 4; g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        card.add(loginButton, g);

        JButton forgot = new JButton("<html><u>Forgot Password</u></html>");
        forgot.setBorderPainted(false);
        forgot.setContentAreaFilled(false);
        forgot.setFocusPainted(false);
        forgot.setForeground(Theme.NAVY);
        forgot.setFont(Theme.BOLD);
        forgot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgot.addActionListener(e -> Theme.info(this,
                "Please contact your system Administrator to reset your password."));
        g.gridy = 5; g.gridx = 0; g.gridwidth = 2; g.fill = GridBagConstraints.NONE;
        g.anchor = GridBagConstraints.CENTER;
        card.add(forgot, g);
        return card;
    }

    private JPanel buildBranding() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel l1 = brand("SCHOOL SUPPLIES");
        JLabel l2 = brand("INVENTORY SYSTEM");
        JLabel tag = new JLabel("Stock Smart, Stay Supplied.");
        tag.setFont(Theme.BASE.deriveFont(Font.BOLD | Font.ITALIC, 15f));
        tag.setForeground(Theme.NAVY);
        tag.setBorder(new EmptyBorder(8, 4, 0, 0));
        p.add(l1);
        p.add(l2);
        p.add(tag);
        return p;
    }

    private JLabel brand(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Impact", Font.PLAIN, 40));
        l.setForeground(Theme.HEADER);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void doLogin() {
        try {
            String username = Validator.requireText(txtUsername.getText(), "Username");
            String password = new String(txtPassword.getPassword());
            if (password.isEmpty()) {
                throw new ValidationException("Password is required.");
            }
            Optional<User> user = Store.get().authenticate(username, password);
            if (!user.isPresent()) {
                Theme.warn(this, "Invalid username or password, or the account is inactive.");
                txtPassword.setText("");
                return;
            }
            Session.login(user.get());
            dispose();
            new MainFrame().setVisible(true);
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        }
    }
}
