package eventplanner.client;

import dto.Supplier;
import java.util.List;

/** A replaceable boundary between the Swing UI and the supplier data source. */
public interface SupplierGateway {
    List<Supplier> fetchSuppliers() throws Exception;
    void updateContact(int supplierId, String phone, String email) throws Exception;
    default void shutdown() {}
}
