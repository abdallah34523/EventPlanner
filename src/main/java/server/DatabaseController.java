package server;

import dto.Supplier;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.util.ArrayList;
import java.util.List;

import javax.swing.text.AbstractDocument.Content;

public class DatabaseController {

    private static final String URL =
            "jdbc:mysql://localhost:3306/eventplanner";

    private static final String USER = "eventplanner_app";

    public static Connection getConnection()
            throws SQLException {

        String password = System.getenv("DB_PASSWORD");

        return DriverManager.getConnection(
                URL, USER, password);
    }

    public static List<Supplier> getSuppliers()
            throws SQLException {

        List<Supplier> suppliers = new ArrayList<>();

        String sql = "SELECT * FROM suppliers ORDER BY supplierId";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Supplier supplier = new Supplier(
                        result.getInt("supplierId"),
                        result.getString("name"),
                        result.getString("serviceType"),
                        result.getString("phone"),
                        result.getString("email")
                );

                suppliers.add(supplier);
            }
        }

        return suppliers;
    }
    public static boolean updateSupplierContact(
        int supplierId, String phone, String email)
        throws SQLException {

    String sql = "UPDATE suppliers "
            + "SET phone = ?, email = ? "
            + "WHERE supplierId = ?";

    try (Connection connection = getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setString(1, phone);
        statement.setString(2, email);
        statement.setInt(3, supplierId);

        int rowsUpdated = statement.executeUpdate();

        return rowsUpdated > 0;
    }
}


    public static void main(String[] args) {

        try {
           
            List<Supplier> suppliers = getSuppliers();

            System.out.println("Database connected successfully!");
            System.out.println("Total suppliers: " + suppliers.size());

            for (Supplier supplier : suppliers) {

                System.out.println(
                        supplier.getSupplierId() + " | " +
                        supplier.getName() + " | " +
                        supplier.getServiceType() + " | " +
                        supplier.getPhone() + " | " +
                        supplier.getEmail()
                );
            }

        } catch (SQLException e) {

            System.out.println("Database operation failed!");
            System.out.println(e.getMessage());
        }
    }
}