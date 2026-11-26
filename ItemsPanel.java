package inventorysystem.ui;

import inventorysystem.model.Category;
import inventorysystem.model.Item;
import inventorysystem.util.Formats;
import inventorysystem.util.Session;
import inventorysystem.util.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ItemsPanel extends ModulePanel {
    private final boolean canEdit = Session.getCurrentUser().getRole().canManageItems();

    // ----- items tab
    private final JTextField txtSku = Theme.field(16);
    private final JTextField txtName = Theme.field(16);
    private final JComboBox<Category> cmbCategory = Theme.combo();
    private final JTextField txtUnit = Theme.field(16);
    private final JTextField txtPrice = Theme.field(16);
    private final JTextField txtReorder = Theme.field(16);
    private final JComboBox<String> cmbStatus = Theme.combo("Active", "Inactive");
    private final DefaultTableModel itemModel = Theme.model("Item ID", "SKU", "Item Name", "Category", "Unit",
            "Unit Price", "Available", "Pending QC", "On-Hand", "Reorder Lvl", "Status");
    private final JTable itemTable = Theme.widths(Theme.table(itemModel), 55, 85, 190, 150, 70, 90, 80, 90, 80, 90, 90);
    private List<Item> shownItems = new ArrayList<>();
    private int selectedItemId = -1;

    private final JTextField txtCategoryName = Theme.field(20);
    private final DefaultTableModel catModel = Theme.model("Category ID", "Name", "No. of Items");
    private final JTable catTable = Theme.table(catModel);
    private List<Category> shownCategories = new ArrayList<>();
    private int selectedCategoryId = -1;

    public ItemsPanel() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Items", buildItemsTab());
        if (canEdit) {
            tabs.addTab("Categories", buildCategoriesTab());
        }
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildItemsTab() {
        JPanel tab = tabPanel();

        if (canEdit) {
            JPanel form = Theme.formPanel();
            Theme.addRow(form, 0, 0, "SKU:", txtSku);
            Theme.addRow(form, 1, 0, "Item Name:", txtName);
            Theme.addRow(form, 2, 0, "Category:", cmbCategory);
            Theme.addRow(form, 3, 0, "Unit:", txtUnit);
            Theme.addRow(form, 0, 1, "Unit Price:", txtPrice);
            Theme.addRow(form, 1, 1, "Reorder Level:", txtReorder);
            Theme.addRow(form, 2, 1, "Status:", cmbStatus);

            JButton btnAdd = Theme.button("Add");
            JButton btnEdit = Theme.button("Edit");
            JButton btnDelete = Theme.button("Delete");
            JButton btnClear = Theme.button("Clear");
            btnAdd.addActionListener(e -> run(() -> saveItem(true)));
            btnEdit.addActionListener(e -> run(() -> saveItem(false)));
            btnDelete.addActionListener(e -> run(this::deleteItem));
            btnClear.addActionListener(e -> clearItemForm());

            JPanel formWrap = new JPanel(new BorderLayout());
            formWrap.setOpaque(false);
            formWrap.add(form, BorderLayout.CENTER);

            JPanel north = new JPanel(new BorderLayout(20, 0));
            north.setOpaque(false);
            north.add(formWrap, BorderLayout.CENTER);
            north.add(Theme.buttonColumn(btnAdd, btnEdit, btnDelete, btnClear), BorderLayout.EAST);
            tab.add(north, BorderLayout.NORTH);

            itemTable.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) onItemSelect();
            });
        }
        tab.add(Theme.scroll(itemTable), BorderLayout.CENTER);
        return tab;
    }

    private void saveItem(boolean isNew) {
        String sku = Validator.requireText(txtSku.getText(), "SKU");
        String name = Validator.requireText(txtName.getText(), "Item name");
        Category category = (Category) cmbCategory.getSelectedItem();
        if (category == null) {
            throw new inventorysystem.util.ValidationException("Category is required. Add a category first.");
        }
        String unit = Validator.requireText(txtUnit.getText(), "Unit");
        double price = Validator.parseNonNegativeDouble(txtPrice.getText(), "Unit Price");
        int reorder = Validator.parseNonNegativeInt(txtReorder.getText(), "Reorder Level");
        boolean active = Validator.isActive(cmbStatus.getSelectedItem());

        if (isNew) {
            store.addItem(sku, name, category.getCategoryId(), unit, price, reorder, active);
            Theme.info(this, "Item added.");
        } else {
            requireSelection(selectedItemId >= 0, "an item");
            store.updateItem(selectedItemId, sku, name, category.getCategoryId(), unit, price, reorder, active);
            Theme.info(this, "Item updated.");
        }
        clearItemForm();
        refresh();
    }

    private void deleteItem() {
        requireSelection(selectedItemId >= 0, "an item");
        if (Theme.confirm(this, "Delete this item? (Items with history are set to Inactive instead.)")) {
            Theme.info(this, store.deleteOrDeactivateItem(selectedItemId));
            clearItemForm();
            refresh();
        }
    }

    private void onItemSelect() {
        int row = itemTable.getSelectedRow();
        if (row < 0 || row >= shownItems.size()) return;
        Item i = shownItems.get(row);
        selectedItemId = i.getItemId();
        txtSku.setText(i.getSku());
        txtName.setText(i.getName());
        for (int k = 0; k < cmbCategory.getItemCount(); k++) {
            if (cmbCategory.getItemAt(k) != null && cmbCategory.getItemAt(k).getCategoryId() == i.getCategoryId()) {
                cmbCategory.setSelectedIndex(k);
            }
        }
        txtUnit.setText(i.getUnit());
        txtPrice.setText(String.format("%.2f", i.getUnitPrice()));
        txtReorder.setText(String.valueOf(i.getReorderLevel()));
        cmbStatus.setSelectedItem(i.isActive() ? "Active" : "Inactive");
    }

    private void clearItemForm() {
        selectedItemId = -1;
        txtSku.setText("");
        txtName.setText("");
        txtUnit.setText("");
        txtPrice.setText("");
        txtReorder.setText("");
        cmbStatus.setSelectedIndex(0);
        if (cmbCategory.getItemCount() > 0) cmbCategory.setSelectedIndex(0);
        itemTable.clearSelection();
    }

    private JPanel buildCategoriesTab() {
        JPanel tab = tabPanel();

        JPanel form = Theme.formPanel();
        Theme.addRow(form, 0, "Category Name:", txtCategoryName);

        JButton btnAdd = Theme.button("Add");
        JButton btnEdit = Theme.button("Edit");
        JButton btnDelete = Theme.button("Delete");
        JButton btnClear = Theme.button("Clear");
        btnAdd.addActionListener(e -> run(() -> {
            store.addCategory(txtCategoryName.getText());
            clearCategoryForm();
            refresh();
        }));
        btnEdit.addActionListener(e -> run(() -> {
            requireSelection(selectedCategoryId >= 0, "a category");
            store.updateCategory(selectedCategoryId, txtCategoryName.getText());
            clearCategoryForm();
            refresh();
        }));
        btnDelete.addActionListener(e -> run(() -> {
            requireSelection(selectedCategoryId >= 0, "a category");
            if (Theme.confirm(this, "Delete this category?")) {
                store.deleteCategory(selectedCategoryId);
                clearCategoryForm();
                refresh();
            }
        }));
        btnClear.addActionListener(e -> clearCategoryForm());

        JPanel north = new JPanel(new BorderLayout(20, 0));
        north.setOpaque(false);
        north.add(form, BorderLayout.CENTER);
        north.add(Theme.buttonColumn(btnAdd, btnEdit, btnDelete, btnClear), BorderLayout.EAST);

        catTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = catTable.getSelectedRow();
            if (row < 0 || row >= shownCategories.size()) return;
            Category c = shownCategories.get(row);
            selectedCategoryId = c.getCategoryId();
            txtCategoryName.setText(c.getName());
        });

        tab.add(north, BorderLayout.NORTH);
        tab.add(Theme.scroll(catTable), BorderLayout.CENTER);
        return tab;
    }

    private void clearCategoryForm() {
        selectedCategoryId = -1;
        txtCategoryName.setText("");
        catTable.clearSelection();
    }

    private JPanel tabPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        return p;
    }
    
    @Override
    public void refresh() {
        Theme.fill(cmbCategory, store.getCategories());

        shownItems = new ArrayList<>(store.getItems());
        itemModel.setRowCount(0);
        for (Item i : shownItems) {
            String status = !i.isActive() ? "Inactive" : (i.isLowStock() ? "Low Stock" : "Active");
            itemModel.addRow(new Object[]{i.getItemId(), i.getSku(), i.getName(), store.categoryName(i.getCategoryId()),
                    i.getUnit(), Formats.money(i.getUnitPrice()), i.getQtyAvailable(), i.getQtyPendingQc(),
                    i.getOnHand(), i.getReorderLevel(), status});
        }

        shownCategories = new ArrayList<>(store.getCategories());
        catModel.setRowCount(0);
        for (Category c : shownCategories) {
            catModel.addRow(new Object[]{c.getCategoryId(), c.getName(), store.countItemsInCategory(c.getCategoryId())});
        }
    }
}
