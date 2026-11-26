package inventorysystem.model;

import java.time.LocalDateTime;

public class QualityCheck {
    private final int qcId;
    private final int itemId;
    private final Integer referencePoId; // null for a manual stock-in
    private final int qtyReceived;
    private int qtyPassed;
    private int qtyRejected;
    private String rejectReason;
    private boolean completed;
    private Integer checkedBy;
    private LocalDateTime checkedDateTime;

    public QualityCheck(int qcId, int itemId, Integer referencePoId, int qtyReceived) {
        this.qcId = qcId;
        this.itemId = itemId;
        this.referencePoId = referencePoId;
        this.qtyReceived = qtyReceived;
    }

    public void complete(int passed, int rejected, String reason, int userId) {
        this.qtyPassed = passed;
        this.qtyRejected = rejected;
        this.rejectReason = reason;
        this.checkedBy = userId;
        this.checkedDateTime = LocalDateTime.now();
        this.completed = true;
    }

    public int getQcId() { return qcId; }
    public int getItemId() { return itemId; }
    public Integer getReferencePoId() { return referencePoId; }
    public int getQtyReceived() { return qtyReceived; }
    public int getQtyPassed() { return qtyPassed; }
    public int getQtyRejected() { return qtyRejected; }
    public String getRejectReason() { return rejectReason; }
    public boolean isCompleted() { return completed; }
    public Integer getCheckedBy() { return checkedBy; }
    public LocalDateTime getCheckedDateTime() { return checkedDateTime; }
}
