package dto;

import java.io.Serializable;

public class Supplier implements Serializable {

    private static final long serialVersionUID = 1L;

    private int supplierId;
    private String name;
    private String serviceType;
    private String phone;
    private String email;

    public Supplier(int supplierId, String name,
                    String serviceType, String phone, String email) {
        this.supplierId = supplierId;
        this.name = name;
        this.serviceType = serviceType;
        this.phone = phone;
        this.email = email;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public String getName() {
        return name;
    }

    public String getServiceType() {
        return serviceType;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}