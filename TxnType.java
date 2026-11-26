package inventorysystem.model;

public enum TxnType {
    RECEIVE("Stock-In"),
    QC_PASS("QC Pass"),
    QC_REJECT("QC Reject"),
    ISSUE("Stock-Out");

    private final String label;

    TxnType(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
