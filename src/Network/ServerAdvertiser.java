package Network;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

public class ServerAdvertiser implements Runnable {
    private final int discoveryPort;
    private final int serverPort;
    private final String username;
    private volatile boolean running = true;
    private String payload;

    public ServerAdvertiser(int serverPort, int discoveryPort, String username) {
        this.serverPort = serverPort;
        this.discoveryPort = discoveryPort;
        this.username = username != null ? username : "Unknown";
        buildPayload();
    }

    private void buildPayload() {
        String host = "unknown";
        try {
            host = InetAddress.getLocalHost().getHostAddress();
        } catch (Exception ignored) {}
        // Include username in payload
        payload = "P2P-SERVER;" + host + ";" + serverPort + ";" + username + ";" + Instant.now().toString();
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        try (DatagramSocket sock = new DatagramSocket()) {
            sock.setBroadcast(true);
            InetAddress broadcast = InetAddress.getByName("255.255.255.255");
            while (running) {
                try {
                    // Refresh the payload every time to update timestamp
                    buildPayload();
                    byte[] buf = payload.getBytes(StandardCharsets.UTF_8);
                    DatagramPacket pkt = new DatagramPacket(buf, buf.length, broadcast, discoveryPort);
                    sock.send(pkt);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                Thread.sleep(2000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}