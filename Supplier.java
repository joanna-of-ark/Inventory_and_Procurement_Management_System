package inventorysystem.model;

public class Supplier {
    private final int supplierId;
    private String name;
    private String contact;
    private String address;
    private boolean active;

    public Supplier(int supplierId, String name, String contact, String address, boolean active) {
        this.supplierId = supplierId;
        this.name = name;
        this.contact = contact;
        this.address = address;
        this.active = active;
    }

    public int getSupplierId() { return supplierId; }
    public String getCode() { return String.format("SUP%04d", supplierId); }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getStatusLabel() { return active ? "Active" : "Inactive"; }

    @Override
    public String toString() { return name; }
}
