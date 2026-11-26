package inventorysystem.data;

import inventorysystem.model.*;
import inventorysystem.util.PasswordUtil;
import inventorysystem.util.ValidationException;
import inventorysystem.util.Validator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public final class Store {
    private static final Store INSTANCE = new Store();

    public static Store get() { return INSTANCE; }

    private final List<User> users = new ArrayList<>();
    private final List<Category> categories = new ArrayList<>();
    private final List<Item> items = new ArrayList<>();
    private final List<Supplier> suppliers = new ArrayList<>();
    private final List<PurchaseOrder> purchaseOrders = new ArrayList<>();
    private final List<StockTransaction> transactions = new ArrayList<>();
    private final List<QualityCheck> qualityChecks = new ArrayList<>();

    private int nextUserId = 1001, nextCategoryId = 1, nextItemId = 1, nextSupplierId = 1,
            nextPoId = 1, nextTxnId = 1, nextQcId = 1;

    private Store() { seed(); }
    
    //Login, get username n password; Optional is a built-in class that returns empty instead of null.
    public Optional<User> authenticate(String username, String password) {
        String hash = PasswordUtil.hash(password);
        for (User u : users) {
            if (u.isActive() && u.getUsername().equalsIgnoreCase(username.trim())
                    && u.getPasswordHash().equals(hash)) {
                return Optional.of(u);
            }
        }
        return Optional.empty();
    }

    public List<User> getUsers() { return Collections.unmodifiableList(users); }

    public User findUser(int id) {
        for (User u : users) if (u.getUserId() == id) return u;
        return null;
    }

    public String userName(int id) {
        User u = findUser(id);
        return u == null ? "-" : u.getUsername();
    }

    public User addUser(String username, String password, Role role, boolean active) {
        String uname = Validator.requireText(username, "Username");
        checkUsernameFree(uname, -1);
        checkPassword(password, true);
        if (role == null) throw new ValidationException("Role is required.");
        User u = new User(nextUserId++, uname, PasswordUtil.hash(password), role, active);
        users.add(u);
        return u;
    }

    //blank password = keep the current password
    public void updateUser(int id, String username, String password, Role role, boolean active) {
        User u = requireUser(id);
        String uname = Validator.requireText(username, "Username");
        checkUsernameFree(uname, id);
        if (role == null) throw new ValidationException("Role is required.");
        if (password != null && !password.isEmpty()) {
            checkPassword(password, false);
            u.setPasswordHash(PasswordUtil.hash(password));
        }
        u.setUsername(uname);
        u.setRole(role);
        u.setActive(active);
    }

    public void setUserActive(int id, boolean active) { requireUser(id).setActive(active); }

    private User requireUser(int id) {
        User u = findUser(id);
        if (u == null) throw new ValidationException("User not found.");
        return u;
    }

    private void checkUsernameFree(String username, int exceptId) {
        for (User u : users) {
            if (u.getUserId() != exceptId && u.getUsername().equalsIgnoreCase(username)) {
                throw new ValidationException("Username '" + username + "' is already taken.");
            }
        }
    }

    private void checkPassword(String password, boolean required) {
        if (password == null || password.isEmpty()) {
            if (required) throw new ValidationException("Password is required.");
            return;
        }
        if (password.length() < 6) throw new ValidationException("Password must be at least 6 characters.");
    }
    
    //categories
    public List<Category> getCategories() { return Collections.unmodifiableList(categories); }

    public Category findCategory(int id) {
        for (Category c : categories) if (c.getCategoryId() == id) return c;
        return null;
    }

    public String categoryName(int id) {
        Category c = findCategory(id);
        return c == null ? "-" : c.getName();
    }

    public int countItemsInCategory(int categoryId) {
        int n = 0;
        for (Item i : items) if (i.getCategoryId() == categoryId) n++;
        return n;
    }

    public Category addCategory(String name) {
        String n = Validator.requireText(name, "Category name");
        checkCategoryFree(n, -1);
        Category c = new Category(nextCategoryId++, n);
        categories.add(c);
        return c;
    }

    public void updateCategory(int id, String name) {
        Category c = findCategory(id);
        if (c == null) throw new ValidationException("Category not found.");
        String n = Validator.requireText(name, "Category name");
        checkCategoryFree(n, id);
        c.setName(n);
    }

    public void deleteCategory(int id) {
        Category c = findCategory(id);
        if (c == null) throw new ValidationException("Category not found.");
        int used = countItemsInCategory(id);
        if (used > 0) {
            throw new ValidationException("Cannot delete: " + used + " item(s) still use this category.");
        }
        categories.remove(c);
    }

    private void checkCategoryFree(String name, int exceptId) {
        for (Category c : categories) {
            if (c.getCategoryId() != exceptId && c.getName().equalsIgnoreCase(name)) {
                throw new ValidationException("Category '" + name + "' already exists.");
            }
        }
    }
    
    //items
    public List<Item> getItems() { return Collections.unmodifiableList(items); }

    public List<Item> getActiveItems() {
        return items.stream().filter(Item::isActive).collect(Collectors.toList());
    }

    public Item findItem(int id) {
        for (Item i : items) if (i.getItemId() == id) return i;
        return null;
    }

    public String itemName(int id) {
        Item i = findItem(id);
        return i == null ? "-" : i.getName();
    }

    /** New items start with zero stock. Stock only enters through Stock-In / PO receiving, then QC (BR-09). */
    public Item addItem(String sku, String name, int categoryId, String unit, double unitPrice,
                        int reorderLevel, boolean active) {
        String s = Validator.requireText(sku, "SKU").toUpperCase();
        checkSkuFree(s, -1);
        Item item = new Item(nextItemId++, s, Validator.requireText(name, "Item name"), categoryId,
                Validator.requireText(unit, "Unit"), unitPrice, 0, 0, reorderLevel, active);
        items.add(item);
        return item;
    }

    public void updateItem(int id, String sku, String name, int categoryId, String unit, double unitPrice,
                           int reorderLevel, boolean active) {
        Item item = findItem(id);
        if (item == null) throw new ValidationException("Item not found.");
        String s = Validator.requireText(sku, "SKU").toUpperCase();
        checkSkuFree(s, id);
        item.setSku(s);
        item.setName(Validator.requireText(name, "Item name"));
        item.setCategoryId(categoryId);
        item.setUnit(Validator.requireText(unit, "Unit"));
        item.setUnitPrice(unitPrice);
        item.setReorderLevel(reorderLevel);
        item.setActive(active);
    }

    // BR-06
    public String deleteOrDeactivateItem(int id) {
        Item item = findItem(id);
        if (item == null) throw new ValidationException("Item not found.");
        if (itemHasHistory(id)) {
            item.setActive(false);
            return "This item has transaction/PO history, so it was set to Inactive instead of deleted.";
        }
        items.remove(item);
        return "Item deleted.";
    }

    private boolean itemHasHistory(int itemId) {
        for (StockTransaction t : transactions) if (t.getItemId() == itemId) return true;
        for (PurchaseOrder po : purchaseOrders) {
            for (PoLine l : po.getLines()) if (l.getItemId() == itemId) return true;
        }
        return false;
    }

    private void checkSkuFree(String sku, int exceptId) {
        for (Item i : items) {
            if (i.getItemId() != exceptId && i.getSku().equalsIgnoreCase(sku)) {
                throw new ValidationException("SKU '" + sku + "' already exists (BR-01).");
            }
        }
    }

    //Suppliers
    public List<Supplier> getSuppliers() { return Collections.unmodifiableList(suppliers); }

    public List<Supplier> getActiveSuppliers() {
        return suppliers.stream().filter(Supplier::isActive).collect(Collectors.toList());
    }

    public Supplier findSupplier(int id) {
        for (Supplier s : suppliers) if (s.getSupplierId() == id) return s;
        return null;
    }

    public String supplierName(int id) {
        Supplier s = findSupplier(id);
        return s == null ? "-" : s.getName();
    }

    public Supplier addSupplier(String name, String contact, String address, boolean active) {
        Supplier s = new Supplier(nextSupplierId++, Validator.requireText(name, "Supplier name"),
                Validator.requirePhone(contact, "Contact"), Validator.requireText(address, "Address"), active);
        suppliers.add(s);
        return s;
    }

    public void updateSupplier(int id, String name, String contact, String address, boolean active) {
        Supplier s = findSupplier(id);
        if (s == null) throw new ValidationException("Supplier not found.");
        s.setName(Validator.requireText(name, "Supplier name"));
        s.setContact(Validator.requirePhone(contact, "Contact"));
        s.setAddress(Validator.requireText(address, "Address"));
        s.setActive(active);
    }
    
    public String deleteOrDeactivateSupplier(int id) {
        Supplier s = findSupplier(id);
        if (s == null) throw new ValidationException("Supplier not found.");
        for (PurchaseOrder po : purchaseOrders) {
            if (po.getSupplierId() == id) {
                s.setActive(false);
                return "This supplier has purchase orders, so it was set to Inactive instead of deleted.";
            }
        }
        suppliers.remove(s);
        return "Supplier deleted.";
    }

    //PO
    public List<PurchaseOrder> getPurchaseOrders() {
        List<PurchaseOrder> copy = new ArrayList<>(purchaseOrders);
        Collections.reverse(copy); //newest first
        return copy;
    }

    public long countPendingPurchaseOrders() {
        return purchaseOrders.stream().filter(p -> p.getStatus() == PoStatus.PENDING).count();
    }

    public PurchaseOrder createPurchaseOrder(int supplierId, List<PoLine> lines, int userId) {
        Supplier s = findSupplier(supplierId);
        if (s == null || !s.isActive()) throw new ValidationException("Select an active supplier.");
        if (lines.isEmpty()) throw new ValidationException("Add at least one item to the purchase order.");
        for (PoLine l : lines) {
            Item item = findItem(l.getItemId());
            if (item == null || !item.isActive()) {
                throw new ValidationException("Inactive items cannot be ordered.");
            }
        }
        PurchaseOrder po = new PurchaseOrder(nextPoId++, supplierId, userId, PoStatus.PENDING, 
        		LocalDateTime.now(), new ArrayList<>(lines));
        purchaseOrders.add(po);
        return po;
    }

    public void cancelPurchaseOrder(int poId) {
        PurchaseOrder po = requirePo(poId);
        if (po.getStatus() != PoStatus.PENDING) {
            throw new ValidationException("Only a Pending purchase order can be cancelled.");
        }
        po.setStatus(PoStatus.CANCELLED);
    }

    public void receivePurchaseOrder(int poId, int userId) {
        PurchaseOrder po = requirePo(poId);
        if (po.getStatus() != PoStatus.PENDING) {
            throw new ValidationException("Only a Pending purchase order can be received. "
                    + "This PO is already " + po.getStatus() + " .");
        }
        for (PoLine line : po.getLines()) {
            Item item = findItem(line.getItemId());
            item.receiveToPendingQc(line.getQtyOrdered());
            logTransaction(item, TxnType.RECEIVE, line.getQtyOrdered(), userId, poId,
                    "Received from " + po.getCode(), LocalDateTime.now());
            qualityChecks.add(new QualityCheck(nextQcId++, item.getItemId(), poId, line.getQtyOrdered()));
        }
        po.setStatus(PoStatus.RECEIVED);
    }

    private PurchaseOrder requirePo(int poId) {
        for (PurchaseOrder po : purchaseOrders) if (po.getPoId() == poId) return po;
        throw new ValidationException("Purchase order not found.");
    }

    //stockin, pending, stockout
    public void stockIn(int itemId, int qty, int userId, String remarks) {
        Item item = requireActiveItem(itemId);
        item.receiveToPendingQc(qty);
        logTransaction(item, TxnType.RECEIVE, qty, userId, null, remarks, LocalDateTime.now());
        qualityChecks.add(new QualityCheck(nextQcId++, itemId, null, qty));
    }

    public void stockOut(int itemId, int qty, int userId, String remarks) {
        Item item = requireActiveItem(itemId);
        item.issue(qty); // throws if qty > Available (BR-03)
        logTransaction(item, TxnType.ISSUE, qty, userId, null, remarks, LocalDateTime.now());
    }

    /** BR-10: passed + rejected must equal received, and a rejection needs a reason. */
    public void recordQualityCheck(int qcId, int passed, int rejected, String reason, int userId) {
        QualityCheck qc = null;
        for (QualityCheck q : qualityChecks) if (q.getQcId() == qcId) qc = q;
        if (qc == null || qc.isCompleted()) throw new ValidationException("Select a pending quality check.");
        if (passed + rejected != qc.getQtyReceived()) {
            throw new ValidationException("Passed + Rejected must equal the quantity received ("
                    + qc.getQtyReceived() + ") (BR-10).");
        }
        if (rejected > 0 && (reason == null || reason.trim().isEmpty())) {
            throw new ValidationException("A reason is required for rejected items (BR-10).");
        }
        Item item = findItem(qc.getItemId());
        item.completeQualityCheck(qc.getQtyReceived(), passed);
        qc.complete(passed, rejected, rejected > 0 ? reason : "", userId);
        LocalDateTime now = LocalDateTime.now();
        if (passed > 0) logTransaction(item, TxnType.QC_PASS, passed, userId, qc.getReferencePoId(), "Passed QC", now);
        if (rejected > 0) logTransaction(item, TxnType.QC_REJECT, rejected, userId, qc.getReferencePoId(), reason, now);
    }

    private Item requireActiveItem(int itemId) {
        Item item = findItem(itemId);
        if (item == null) throw new ValidationException("Select an item.");
        if (!item.isActive()) throw new ValidationException("Inactive items cannot be used in transactions (BR-06).");
        return item;
    }

    private void logTransaction(Item item, TxnType type, int qty, int userId, Integer poId,
                                String remarks, LocalDateTime when) {
        transactions.add(new StockTransaction(nextTxnId++, item.getItemId(), type, qty, when, userId, poId, remarks));
    }

    // dashboard/reports, latest first
    public List<StockTransaction> getTransactions() {
        List<StockTransaction> copy = new ArrayList<>(transactions);
        Collections.reverse(copy);
        return copy;
    }

    public List<StockTransaction> getRecentTransactions(int limit) {
        List<StockTransaction> all = getTransactions();
        return all.subList(0, Math.min(limit, all.size()));
    }

    public List<QualityCheck> getPendingQualityChecks() {
        return qualityChecks.stream().filter(q -> !q.isCompleted()).collect(Collectors.toList());
    }

    public List<Item> getLowStockItems() {
        return items.stream().filter(i -> i.isActive() && i.isLowStock()).collect(Collectors.toList());
    }

    public int totalAvailable() {
        int n = 0;
        for (Item i : items) if (i.isActive()) n += i.getQtyAvailable();
        return n;
    }

    public int totalPendingQc() {
        int n = 0;
        for (Item i : items) if (i.isActive()) n += i.getQtyPendingQc();
        return n;
    }

    //seed = start; users available
    private void seed() {
        users.add(new User(nextUserId++, "admin", PasswordUtil.hash("admin123"), Role.ADMIN, true));
        users.add(new User(nextUserId++, "staff", PasswordUtil.hash("staff123"), Role.INVENTORY_STAFF, true));
        users.add(new User(nextUserId++, "purchasing", PasswordUtil.hash("purchasing123"), Role.PURCHASING_OFFICER, true));
    }
}
