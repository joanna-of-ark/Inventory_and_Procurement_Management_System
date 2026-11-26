package inventorysystem.ui;

import inventorysystem.model.Role;
import inventorysystem.model.User;
import inventorysystem.util.Validator;
import inventorysystem.util.ValidationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class UsersPanel extends ModulePanel {
    private final JTextField txtId = Theme.field(18);
    private final JTextField txtUsername = Theme.field(18);
    private final JPasswordField txtPassword = Theme.passwordField(18);
    private final JComboBox<Role> cmbRole = Theme.combo(Role.values());
    private final JComboBox<String> cmbStatus = Theme.combo("Active", "Inactive");
    private final DefaultTableModel model = Theme.model("User ID", "Username", "Role", "Status");
    private final JTable table = Theme.table(model);
    private List<User> shown = new ArrayList<>();
    private int selectedId = -1;

    public UsersPanel() {
        txtId.setEditable(false);
        txtId.setText("");

        JPanel form = Theme.formPanel();
        Theme.addRow(form, 0, "User ID:", txtId);
        Theme.addRow(form, 1, "Username:", txtUsername);
        Theme.addRow(form, 2, "Password:", txtPassword);
        Theme.addRow(form, 3, "Role:", cmbRole);
        Theme.addRow(form, 4, "Status:", cmbStatus);

        JLabel hint = new JLabel("When editing, leave Password blank to keep the current one.");
        hint.setForeground(Theme.NAVY);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));

        JButton btnAdd = Theme.button("Add");
        JButton btnEdit = Theme.button("Edit");
        JButton btnDeactivate = Theme.button("Deactivate");
        JButton btnClear = Theme.button("Clear");
        btnAdd.addActionListener(e -> run(this::onAdd));
        btnEdit.addActionListener(e -> run(this::onEdit));
        btnDeactivate.addActionListener(e -> run(this::onDeactivate));
        btnClear.addActionListener(e -> clearForm());

        JPanel north = new JPanel(new BorderLayout(20, 4));
        north.setOpaque(false);
        JPanel formWrap = new JPanel(new BorderLayout());
        formWrap.setOpaque(false);
        formWrap.add(form, BorderLayout.CENTER);
        formWrap.add(hint, BorderLayout.SOUTH);
        north.add(formWrap, BorderLayout.CENTER);
        north.add(Theme.buttonColumn(btnAdd, btnEdit, btnDeactivate, btnClear), BorderLayout.EAST);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onSelect();
        });

        add(north, BorderLayout.NORTH);
        add(Theme.scroll(table), BorderLayout.CENTER);
    }

    private boolean isActiveSelected() {
        return Validator.isActive(cmbStatus.getSelectedItem());
    }

    private void onAdd() {
        store.addUser(Validator.requireText(txtUsername.getText(), "Username"),
                new String(txtPassword.getPassword()), (Role) cmbRole.getSelectedItem(), isActiveSelected());
        Theme.info(this, "User added.");
        clearForm();
        refresh();
    }

    private void onEdit() {
        requireSelection(selectedId >= 0, "a user");
        if (selectedId == currentUserId() && !isActiveSelected()) {
            throw new ValidationException("You cannot deactivate your own account.");
        }
        store.updateUser(selectedId, txtUsername.getText(), new String(txtPassword.getPassword()),
                (Role) cmbRole.getSelectedItem(), isActiveSelected());
        Theme.info(this, "User updated.");
        clearForm();
        refresh();
    }

    private void onDeactivate() {
        requireSelection(selectedId >= 0, "a user");
        if (selectedId == currentUserId()) {
            throw new ValidationException("You cannot deactivate your own account.");
        }
        if (Theme.confirm(this, "Deactivate this user? They will no longer be able to log in.")) {
            store.setUserActive(selectedId, false);
            clearForm();
            refresh();
        }
    }

    private void onSelect() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) return;
        User u = shown.get(row);
        selectedId = u.getUserId();
        txtId.setText(u.getCode());
        txtUsername.setText(u.getUsername());
        txtPassword.setText("");
        cmbRole.setSelectedItem(u.getRole());
        cmbStatus.setSelectedItem(u.getStatusLabel());
    }

    private void clearForm() {
        selectedId = -1;
        txtId.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        cmbRole.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    @Override
    public void refresh() {
        shown = new ArrayList<>(store.getUsers());
        model.setRowCount(0);
        for (User u : shown) {
            model.addRow(new Object[]{u.getCode(), u.getUsername(), u.getRole().getLabel(), u.getStatusLabel()});
        }
    }
}
