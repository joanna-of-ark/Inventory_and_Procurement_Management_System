package inventorysystem.model;

import java.time.LocalDateTime;
import java.util.List;

public class PurchaseOrder {
    private final int poId;
    private final int supplierId;
    private final int createdBy;
    private PoStatus status;
    private final LocalDateTime dateCreated;
    private final List<PoLine> lines;

    public PurchaseOrder(int poId, int supplierId, int createdBy, PoStatus status,
                         LocalDateTime dateCreated, List<PoLine> lines) {
        this.poId = poId;
        this.supplierId = supplierId;
        this.createdBy = createdBy;
        this.status = status;
        this.dateCreated = dateCreated;
        this.lines = lines;
    }

    public static String formatCode(int poId) { return String.format("PO-%04d", poId); }

    public double getTotal() {
        double total = 0;
        for (PoLine line : lines) {
            total += line.getAmount();
        }
        return total;
    }

    public int getPoId() { return poId; }
    public String getCode() { return formatCode(poId); }
    public int getSupplierId() { return supplierId; }
    public int getCreatedBy() { return createdBy; }
    public PoStatus getStatus() { return status; }
    public void setStatus(PoStatus status) { this.status = status; }
    public LocalDateTime getDateCreated() { return dateCreated; }
    public List<PoLine> getLines() { return lines; }
}
