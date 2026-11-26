package inventorysystem.model;

public enum PoStatus {
    PENDING("Pending"), RECEIVED("Received"), CANCELLED("Cancelled");

    private final String label;

    PoStatus(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
