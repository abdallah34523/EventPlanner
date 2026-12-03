package eventplanner.client;

import dto.Supplier;
import java.util.ArrayList;
import java.util.List;

/** Local-only demo. Use run_demo.bat to test the GUI without the server. */
public final class DemoSupplierGateway implements SupplierGateway {
    private final List<Supplier> suppliers = new ArrayList<>(List.of(
            new Supplier(101, "Demo Photography", "Photography", "050-000-0001", "photo@example.com"),
            new Supplier(102, "Demo Catering", "Catering", "050-000-0002", "catering@example.com"),
            new Supplier(103, "Demo Flowers", "Florist", "050-000-0003", "flowers@example.com"),
            new Supplier(104, "Demo Music", "DJ", "050-000-0004", "music@example.com"),
            new Supplier(105, "Demo Venue", "Venue", "050-000-0005", "venue@example.com"),
            new Supplier(106, "Demo Decoration", "Decor", "050-000-0006", "decor@example.com")
    ));

    @Override
    public synchronized List<Supplier> fetchSuppliers() {
        return new ArrayList<>(suppliers);
    }

    @Override
    public synchronized void updateContact(int supplierId, String phone, String email) {
        for (Supplier supplier : suppliers) {
            if (supplier.getSupplierId() == supplierId) {
                supplier.setPhone(phone);
                supplier.setEmail(email);
                return;
            }
        }
        throw new IllegalArgumentException("Supplier not found: " + supplierId);
    }
}
