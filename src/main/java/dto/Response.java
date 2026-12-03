package dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Response implements Serializable {

    private static final long serialVersionUID = 1L;

    private String status;
    private List<Supplier> suppliers;
    private String errorMessage;

    public Response(String status) {
        this.status = status;
    }

    public Response(String status, List<Supplier> suppliers) {
        this.status = status;
        this.suppliers = new ArrayList<>();

        for (Supplier supplier : suppliers) {
            this.suppliers.add(new Supplier(
                    supplier.getSupplierId(),
                    supplier.getName(),
                    supplier.getServiceType(),
                    supplier.getPhone(),
                    supplier.getEmail()
            ));
        }
    }

    public Response(String status, String errorMessage) {
        this.status = status;
        this.errorMessage = errorMessage;
    }

    public String getStatus() {
        return status;
    }

    public List<Supplier> getSuppliers() {
        return suppliers;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
