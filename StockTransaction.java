package inventorysystem.model;

import java.time.LocalDateTime;

public class StockTransaction {
    private final int txnId;
    private final int itemId;
    private final TxnType type;
    private final int quantity;
    private final LocalDateTime dateTime;
    private final int userId;
    private final Integer referencePoId; // null when the stock did not come from a PO
    private final String remarks;

    public StockTransaction(int txnId, int itemId, TxnType type, int quantity, LocalDateTime dateTime,
                            int userId, Integer referencePoId, String remarks) {
        this.txnId = txnId;
        this.itemId = itemId;
        this.type = type;
        this.quantity = quantity;
        this.dateTime = dateTime;
        this.userId = userId;
        this.referencePoId = referencePoId;
        this.remarks = remarks;
    }

    public int getTxnId() { return txnId; }
    public int getItemId() { return itemId; }
    public TxnType getType() { return type; }
    public int getQuantity() { return quantity; }
    public LocalDateTime getDateTime() { return dateTime; }
    public int getUserId() { return userId; }
    public Integer getReferencePoId() { return referencePoId; }
    public String getRemarks() { return remarks; }
}
