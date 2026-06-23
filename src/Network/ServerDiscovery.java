package Network;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import DataBase.PeerStorage;

/**
 * Listens for UDP announcements and maintains a recent server list.
 */
public class ServerDiscovery implements Runnable {
    public static final int DEFAULT_DISCOVERY_PORT = 5001;
    private final int port;
    private volatile boolean running = true;
    private final Map<String, Discovered> map = new ConcurrentHashMap<>();

    // New PeerStorage instance for serialized saving
    private final PeerStorage peerStorage = new PeerStorage();

    public static class Discovered {
        public final String host;
        public final int serverPort;
        public volatile Instant lastSeen;

        public Discovered(String host, int serverPort) {
            this.host = host; this.serverPort = serverPort; this.lastSeen = Instant.now();
        }

        public String toDisplay() {
            return host + ":" + serverPort;
        }
    }

    public ServerDiscovery() { this(DEFAULT_DISCOVERY_PORT); }
    public ServerDiscovery(int port) { this.port = port; }

    public void stop() { running = false; }

    @Override
    public void run() {
        byte[] buf = new byte[512];
        try (DatagramSocket sock = new DatagramSocket(port)) {
            sock.setSoTimeout(2000);
            while (running) {
                DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                try {
                    sock.receive(pkt);
                    String s = new String(pkt.getData(), pkt.getOffset(), pkt.getLength(), StandardCharsets.UTF_8).trim();
                    // expected: P2P-SERVER;host;port;username;timestamp
                    if (s.startsWith("P2P-SERVER;")) {
                        String[] parts = s.split(";");
                        if (parts.length >= 4) {
                            String host = parts[1];
                            int sp = Integer.parseInt(parts[2]);
                            String username = parts[3];
                            String key = host + ":" + sp;
                            map.put(key, new Discovered(host, sp));
                            // Save username using PeerStorage serialization instead of DB
                            peerStorage.upsertPeer(host, sp, username);
                        }
                    }
                } catch (SocketTimeoutException ste) {
                    // remove stale entries older than 6s
                    var it = map.entrySet().iterator();
                    var now = Instant.now();
                    while (it.hasNext()) {
                        var e = it.next();
                        if (e.getValue().lastSeen.plusSeconds(6).isBefore(now)) it.remove();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Discovered> getAvailableServers() {
        return new ArrayList<>(map.values());
    }
}
