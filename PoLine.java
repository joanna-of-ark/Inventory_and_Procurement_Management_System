package inventorysystem.model;

public class PoLine {
    private final int itemId;
    private final int qtyOrdered;
    private final double unitCost;

    public PoLine(int itemId, int qtyOrdered, double unitCost) {
        this.itemId = itemId;
        this.qtyOrdered = qtyOrdered;
        this.unitCost = unitCost;
    }

    public int getItemId() { return itemId; }
    public int getQtyOrdered() { return qtyOrdered; }
    public double getUnitCost() { return unitCost; }
    public double getAmount() { return qtyOrdered * unitCost; }
}
