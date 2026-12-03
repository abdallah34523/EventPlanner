package eventplanner.client;

import javax.swing.SwingUtilities;

/** Run with optional arguments: HOST PORT (default: localhost 5555). */
public final class ClientMain {
    private ClientMain() {}

    public static void main(String[] args) {
        String host = args.length >= 1 ? args[0] : "localhost";
        int port;
        try {
            port = args.length >= 2 ? Integer.parseInt(args[1]) : 5555;
            if (port < 1 || port > 65535) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            System.err.println("Port must be between 1 and 65535.");
            return;
        }
        SwingUtilities.invokeLater(() ->
                new SupplierCatalogFrame(new OcsfSupplierGateway(host, port)).setVisible(true));
    }
}
