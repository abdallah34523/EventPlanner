package dto;

import java.io.Serializable;

public class Request implements Serializable {

    private static final long serialVersionUID = 1L;

    private String action;
    private int supplierId;
    private String phone;
    private String email;

    public Request(String action) {
        this.action = action;
    }

    public Request(String action, int supplierId,
                   String phone, String email) {
        this.action = action;
        this.supplierId = supplierId;
        this.phone = phone;
        this.email = email;
    }

    public String getAction() {
        return action;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }
}