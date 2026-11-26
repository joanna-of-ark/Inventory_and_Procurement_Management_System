package inventorysystem.model;

import java.util.EnumSet;
import java.util.Set;

public enum Role {
    ADMIN("Admin"),
    INVENTORY_STAFF("Inventory Staff"),
    PURCHASING_OFFICER("Purchasing Officer");

    private final String label;

    Role(String label) { this.label = label; }

    public String getLabel() { return label; }

    /** Modules this role can open. EnumSet keeps them in AppModule order, which is the sidebar order. */
    public Set<AppModule> getModules() {
        Set<AppModule> modules = EnumSet.of(AppModule.DASHBOARD, AppModule.ITEMS, AppModule.ALERTS_REPORTS);
        switch (this) {
            case ADMIN:
                modules.addAll(EnumSet.allOf(AppModule.class)); // Admin = everything
                break;
            case INVENTORY_STAFF:
                modules.add(AppModule.STOCK);
                break;
            case PURCHASING_OFFICER:
                modules.add(AppModule.SUPPLIERS);
                modules.add(AppModule.PURCHASE_ORDERS);
                break;
        }
        return modules;
    }

    public boolean can(AppModule module) { return getModules().contains(module); }

    /** Only Admin may add, edit or delete items and categories; the other roles can only view items. */
    public boolean canManageItems() { return this == ADMIN; }

    @Override
    public String toString() { return label; }
}
