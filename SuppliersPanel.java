package inventorysystem.ui;

import inventorysystem.model.Supplier;
import inventorysystem.util.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SuppliersPanel extends ModulePanel {
    private final JTextField txtId = Theme.field(18);
    private final JTextField txtName = Theme.field(18);
    private final JTextField txtContact = Theme.field(18);
    private final JTextField txtAddress = Theme.field(18);
    private final JComboBox<String> cmbStatus = Theme.combo("Active", "Inactive");
    private final JTextField txtSearch = Theme.field(22);
    private final DefaultTableModel model = Theme.model("Supplier ID", "Name", "Contact", "Address", "Status");
    private final JTable table = Theme.widths(Theme.table(model), 90, 200, 130, 330, 80);
    private List<Supplier> shown = new ArrayList<>();
    private int selectedId = -1;

    public SuppliersPanel() {
        txtId.setEditable(false);
        txtId.setText("");

        JPanel form = Theme.formPanel();
        Theme.addRow(form, 0, "Supplier ID:", txtId);
        Theme.addRow(form, 1, "Name:", txtName);
        Theme.addRow(form, 2, "Contact:", txtContact);
        Theme.addRow(form, 3, "Address:", txtAddress);
        Theme.addRow(form, 4, "Status:", cmbStatus);

        JButton btnAdd = Theme.button("Add");
        JButton btnEdit = Theme.button("Edit");
        JButton btnDelete = Theme.button("Delete");
        JButton btnClear = Theme.button("Clear");
        btnAdd.addActionListener(e -> run(this::onAdd));
        btnEdit.addActionListener(e -> run(this::onEdit));
        btnDelete.addActionListener(e -> run(this::onDelete));
        btnClear.addActionListener(e -> clearForm());

        JPanel north = new JPanel(new BorderLayout(20, 0));
        north.setOpaque(false);
        north.add(form, BorderLayout.CENTER);
        north.add(Theme.buttonColumn(btnAdd, btnEdit, btnDelete, btnClear), BorderLayout.EAST);

        JButton btnSearch = Theme.button("Search");
        btnSearch.addActionListener(e -> refresh());
        txtSearch.addActionListener(e -> refresh());
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchRow.setOpaque(false);
        searchRow.add(Theme.label("Search:"));
        searchRow.add(txtSearch);
        searchRow.add(btnSearch);

        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setOpaque(false);
        center.add(searchRow, BorderLayout.NORTH);
        center.add(Theme.scroll(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onSelect();
        });

        add(north, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private boolean isActiveSelected() {
        return Validator.isActive(cmbStatus.getSelectedItem());
    }

    private void onAdd() {
        store.addSupplier(txtName.getText(), txtContact.getText(), txtAddress.getText(), isActiveSelected());
        Theme.info(this, "Supplier added.");
        clearForm();
        refresh();
    }

    private void onEdit() {
        requireSelection(selectedId >= 0, "a supplier");
        store.updateSupplier(selectedId, txtName.getText(), txtContact.getText(), txtAddress.getText(), isActiveSelected());
        Theme.info(this, "Supplier updated.");
        clearForm();
        refresh();
    }

    private void onDelete() {
        requireSelection(selectedId >= 0, "a supplier");
        if (Theme.confirm(this, "Delete this supplier? (Suppliers with purchase orders are set to Inactive instead.)")) {
            Theme.info(this, store.deleteOrDeactivateSupplier(selectedId));
            clearForm();
            refresh();
        }
    }

    private void onSelect() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) return;
        Supplier s = shown.get(row);
        selectedId = s.getSupplierId();
        txtId.setText(s.getCode());
        txtName.setText(s.getName());
        txtContact.setText(s.getContact());
        txtAddress.setText(s.getAddress());
        cmbStatus.setSelectedItem(s.getStatusLabel());
    }

    private void clearForm() {
        selectedId = -1;
        txtId.setText("");
        txtName.setText("");
        txtContact.setText("");
        txtAddress.setText("");
        cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    private boolean matches(Supplier s, String q) {
        return q.isEmpty() || s.getName().toLowerCase().contains(q) || s.getContact().toLowerCase().contains(q)
                || s.getAddress().toLowerCase().contains(q) || s.getCode().toLowerCase().contains(q);
    }

    @Override
    public void refresh() {
        String q = txtSearch.getText().trim().toLowerCase();
        shown = new ArrayList<>();
        model.setRowCount(0);
        for (Supplier s : store.getSuppliers()) {
            if (matches(s, q)) {
                shown.add(s);
                model.addRow(new Object[]{s.getCode(), s.getName(), s.getContact(), s.getAddress(), s.getStatusLabel()});
            }
        }
    }
}
