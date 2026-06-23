package Network;

import java.io.File;
import java.net.Socket;
import java.nio.file.Path;

public class IntegrationFacade {
    private static Thread serverThread;
    private static Thread advertiserThread;
    private static ServerAdvertiser advertiser;
    private static Thread discoveryThread;
    private static ServerDiscovery discovery;

    public static void sendFile(String host, int port, File file) throws Exception {
        try (Socket socket = new Socket(host, port)) {
            FileSender.sendFile(socket, file.toPath());
        }
    }

    // IMPORTANT: This method must start BOTH server AND advertiser
    public static Thread startServer(int port, Path outputDir, String username) {
        // Start server thread
        serverThread = new Thread(() -> {
            try {
                new Server(port, outputDir).start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, "Gui-Server-Thread");
        serverThread.setDaemon(true);
        serverThread.start();

        // Start advertiser with username
        advertiser = new ServerAdvertiser(port, ServerDiscovery.DEFAULT_DISCOVERY_PORT, username);
        advertiserThread = new Thread(advertiser, "Server-Advertiser");
        advertiserThread.setDaemon(true);
        advertiserThread.start();

        return serverThread;
    }

    public static void stopServerAdvertising() {
        if (advertiser != null) advertiser.stop();
        advertiser = null;
    }

    public static ServerDiscovery startDiscovery() {
        if (discovery != null) return discovery;
        discovery = new ServerDiscovery();
        discoveryThread = new Thread(discovery, "Gui-Discovery");
        discoveryThread.setDaemon(true);
        discoveryThread.start();
        return discovery;
    }

    public static void stopDiscovery() {
        if (discovery != null) discovery.stop();
        discovery = null;
    }
}
