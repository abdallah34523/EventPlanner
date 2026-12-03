package server;

import dto.Request;
import dto.Response;
import dto.Supplier;
import ocsf.server.AbstractServer;
import ocsf.server.ConnectionToClient;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class EventPlannerServer extends AbstractServer {

    public EventPlannerServer(int port) {
        super(port);
    }

    @Override
    protected synchronized void handleMessageFromClient(
            Object msg, ConnectionToClient client) {

        if (!(msg instanceof Request)) {
            sendResponse(client,
                    new Response("ERROR", "Invalid request"));
            return;
        }

        Request request = (Request) msg;

        if (request.getAction() == null) {
            sendResponse(client,
                    new Response("ERROR", "Missing action"));
            return;
        }

        switch (request.getAction()) {

            case "GET_SUPPLIERS":
                getSuppliers(client);
                break;

            case "UPDATE_SUPPLIER_CONTACT":
                updateSupplierContact(request, client);
                break;

            default:
                sendResponse(client,
                        new Response("ERROR", "Unknown action"));
        }
    }

    private void getSuppliers(ConnectionToClient client) {

        try {

            List<Supplier> suppliers =
                    DatabaseController.getSuppliers();

            sendResponse(client,
                    new Response("SUPPLIERS_LIST", suppliers));

        } catch (SQLException e) {

            System.err.println(
                    "Database error: " + e.getMessage());

            sendResponse(client,
                    new Response("ERROR",
                            "Failed to load suppliers"));
        }
    }

    private void updateSupplierContact(
            Request request, ConnectionToClient client) {

        int supplierId = request.getSupplierId();
        String phone = request.getPhone();
        String email = request.getEmail();

        if (phone == null || !phone.matches("0[0-9]{8,9}")) {
            sendResponse(client,
                    new Response("ERROR", "Invalid phone number"));
            return;
        }

        if (email == null ||
                !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            sendResponse(client,
                    new Response("ERROR", "Invalid email address"));
            return;
        }

        try {

            boolean updated =
                    DatabaseController.updateSupplierContact(
                            supplierId, phone, email);

            if (updated) {

                sendResponse(client,
                        new Response("UPDATE_SUCCESS"));

            } else {

                sendResponse(client,
                        new Response("ERROR", "Supplier not found"));
            }

        } catch (SQLException e) {

            System.err.println(
                    "Database error: " + e.getMessage());

            sendResponse(client,
                    new Response("ERROR",
                            "Failed to update supplier"));
        }
    }

    private void sendResponse(
            ConnectionToClient client, Response response) {

        try {

            client.sendToClient(response);

        } catch (IOException e) {

            System.out.println(
                    "Error sending response: " + e.getMessage());
        }
    }
}