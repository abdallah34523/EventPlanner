package eventplanner.client;

import javax.swing.SwingUtilities;

/** Optional fallback to check UI when the real server is not available. */
public final class DemoClientMain {
    private DemoClientMain() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new SupplierCatalogFrame(new DemoSupplierGateway()).setVisible(true));
    }
}
