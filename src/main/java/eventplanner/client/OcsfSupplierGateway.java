package eventplanner.client;

import dto.Request;
import dto.Response;
import dto.Supplier;
import ocsf.client.AbstractClient;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * OCSF client using the EXACT Request/Response/Supplier classes shared by the server.
 * The GUI calls these blocking methods only from SwingWorker background threads.
 * The protocol permits one outstanding request on a connection (no request ID).
 */
public final class OcsfSupplierGateway extends AbstractClient implements SupplierGateway {
    private static final int TIMEOUT_SECONDS = 12;
    private final Object requestLock = new Object();
    private volatile CompletableFuture<Response> pendingResponse;

    public OcsfSupplierGateway(String host, int port) {
        super(host, port);
    }

    @Override
    public List<Supplier> fetchSuppliers() throws Exception {
        Response response = exchange(new Request("GET_SUPPLIERS"));
        if (!"SUPPLIERS_LIST".equals(response.getStatus())) {
            throw new IOException("Unexpected server status for GET_SUPPLIERS: " + response.getStatus());
        }
        if (response.getSuppliers() == null) {
            throw new IOException("Server returned SUPPLIERS_LIST without a list.");
        }
        return List.copyOf(response.getSuppliers());
    }

    @Override
    public void updateContact(int supplierId, String phone, String email) throws Exception {
        Response response = exchange(new Request(
                "UPDATE_SUPPLIER_CONTACT", supplierId, phone, email));
        if (!"UPDATE_SUCCESS".equals(response.getStatus())) {
            throw new IOException("Unexpected server status for UPDATE_SUPPLIER_CONTACT: "
                    + response.getStatus());
        }
        // SupplierCatalogFrame immediately calls fetchSuppliers() after success.
    }

    private Response exchange(Request request) throws Exception {
        synchronized (requestLock) {
            if (!isConnected()) {
                openConnection();
            }
            CompletableFuture<Response> reply = new CompletableFuture<>();
            pendingResponse = reply;
            try {
                sendToServer(request);
                Response result = reply.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                if ("ERROR".equals(result.getStatus())) {
                    String message = result.getErrorMessage();
                    throw new IOException(message == null || message.isBlank()
                            ? "Server rejected the request." : message);
                }
                return result;
            } catch (TimeoutException e) {
                // Discard the connection so a delayed reply cannot be confused with
                // the reply to the next request (the protocol has no request IDs).
                disconnectQuietly();
                throw new IOException("No response from server within "
                        + TIMEOUT_SECONDS + " seconds.", e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                disconnectQuietly();
                throw new IOException("Request interrupted.", e);
            } catch (ExecutionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof Exception) throw (Exception) cause;
                throw new IOException("Network error.", cause);
            } catch (IOException e) {
                // Also disconnect after write failures to keep request/response state consistent.
                disconnectQuietly();
                throw e;
            } finally {
                pendingResponse = null;
            }
        }
    }

    @Override
    protected void handleMessageFromServer(Object message) {
        CompletableFuture<Response> waiting = pendingResponse;
        if (waiting == null) {
            System.err.println("Unexpected unsolicited message from server: " + message);
            return;
        }
        if (message instanceof Response) {
            waiting.complete((Response) message);
        } else {
            waiting.completeExceptionally(
                    new IOException("Expected dto.Response, received "
                            + (message == null ? "null" : message.getClass().getName())));
        }
    }

    @Override
    protected void connectionException(Exception exception) {
        CompletableFuture<Response> waiting = pendingResponse;
        if (waiting != null) waiting.completeExceptionally(exception);
    }

    @Override
    protected void connectionClosed() {
        CompletableFuture<Response> waiting = pendingResponse;
        if (waiting != null) {
            waiting.completeExceptionally(new IOException("Server connection closed."));
        }
    }

    private void disconnectQuietly() {
        try {
            if (isConnected()) closeConnection();
        } catch (IOException ignored) {
            // A later request will attempt to reconnect.
        }
    }

    @Override
    public void shutdown() {
        disconnectQuietly();
    }
}
