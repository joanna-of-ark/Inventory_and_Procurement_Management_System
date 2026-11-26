package inventorysystem.model;

import inventorysystem.util.ValidationException;

public class Item {
    private final int itemId;
    private String sku;
    private String name;
    private int categoryId;
    private String unit;
    private double unitPrice;
    private int qtyAvailable;
    private int qtyPendingQc;
    private int reorderLevel;
    private boolean active;

    public Item(int itemId, String sku, String name, int categoryId, String unit, double unitPrice,
                int qtyAvailable, int qtyPendingQc, int reorderLevel, boolean active) {
        this.itemId = itemId;
        this.sku = sku;
        this.name = name;
        this.categoryId = categoryId;
        this.unit = unit;
        this.unitPrice = unitPrice;
        this.qtyAvailable = qtyAvailable;
        this.qtyPendingQc = qtyPendingQc;
        this.reorderLevel = reorderLevel;
        this.active = active;
    }

    public void receiveToPendingQc(int qty) {
        qtyPendingQc += qty;
    }

    public void completeQualityCheck(int received, int passed) {
        if (received > qtyPendingQc) {
            throw new ValidationException("Pending QC quantity is lower than the quantity being checked.");
        }
        qtyPendingQc -= received;
        qtyAvailable += passed;
    }

    public void issue(int qty) {
        if (qty > qtyAvailable) {
            throw new ValidationException("Insufficient Available stock. Available: " + qtyAvailable
                    + " (stock still in Pending QC cannot be issued).");
        }
        qtyAvailable -= qty;
    }

    public int getOnHand() { return qtyAvailable + qtyPendingQc; }

    public boolean isLowStock() { return qtyAvailable <= reorderLevel; }

    public int getItemId() { return itemId; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
    public int getQtyAvailable() { return qtyAvailable; }
    public int getQtyPendingQc() { return qtyPendingQc; }
    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() { return sku + " - " + name; }
}
