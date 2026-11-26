package inventorysystem.model;

public enum AppModule {
    DASHBOARD("Dashboard", "DASHBOARD"),
    USERS("Users", "USER MANAGEMENT"),
    ITEMS("Items", "ITEM MANAGEMENT"),
    SUPPLIERS("Suppliers", "SUPPLIER MANAGEMENT"),
    PURCHASE_ORDERS("Purchase Orders", "PURCHASE ORDERS"),
    STOCK("Stock-In / Out / QC", "STOCK-IN, QUALITY CHECK & STOCK-OUT"),
    ALERTS_REPORTS("Low Stock & Reports", "LOW STOCK ALERTS & REPORTS");

    private final String label;
    private final String title;

    AppModule(String label, String title) {
        this.label = label;
        this.title = title;
    }

    public String getLabel() { return label; }
    public String getTitle() { return title; }
}
