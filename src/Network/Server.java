package Network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Server {
    private final int port;
    private final Path outputDir;

    public Server(int port, Path outputDir) {
        this.port = port;
        this.outputDir = outputDir;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            log("Server listening on port " + port + ", saving to: " + outputDir.toAbsolutePath());
            while (true) {
                Socket client = serverSocket.accept();
                log("Client connected: " + client.getRemoteSocketAddress());
                // Handle each client in a thread
                new Thread(() -> handleClient(client)).start();
            }
        }
    }

    private void handleClient(Socket client) {
        try (client) {
            var saved = FileReceiver.receiveToDirectory(client, outputDir);
            log("Received file: " + saved.toAbsolutePath());

            // Popup notification on file received
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                "File received successfully!\n\nFile: " + saved.getFileName() + 
                "\nLocation: " + saved.toAbsolutePath(),
                "File Received",
                JOptionPane.INFORMATION_MESSAGE));
        } catch (IOException e) {
            log("Error handling client: " + e.getMessage());
        }
    }


    private static void log(String msg) {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("[" + ts + "] " + msg);
    }

    public static void main(String[] args) throws IOException {
        int port = 5000;
        // Default to Desktop/received
        Path out = defaultDesktopReceived();
        if (args.length >= 1) {
            try { port = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }
        if (args.length >= 2) {
            out = Paths.get(args[1]);
        }
        new Server(port, out).start();
    }

    private static Path defaultDesktopReceived() {
        String userHome = System.getProperty("user.home");
        // Common Desktop locations (OneDrive or local)
        Path[] candidates = new Path[] {
            Paths.get(userHome, "OneDrive", "Desktop", "received"),
            Paths.get(userHome, "Desktop", "received"),
        };
        for (Path p : candidates) {
            try {
                java.nio.file.Files.createDirectories(p);
                return p;
            } catch (IOException ignored) {
                // try next
            }
        }
        // Fallback to working dir
        Path fallback = Paths.get("received");
        try { java.nio.file.Files.createDirectories(fallback); } catch (IOException ignored) {}
        return fallback;
    }
}
