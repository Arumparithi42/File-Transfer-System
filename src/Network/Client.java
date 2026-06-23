package Network;

import java.io.IOException;
import java.net.Socket;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Client {
    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.out.println("Usage: java -cp bin Network.Client <host> <file-path> [port]");
            return;
        }
        String host = args[0];
        Path file = Paths.get(args[1]);
        int port = (args.length >= 3) ? Integer.parseInt(args[2]) : 5000;

        try (Socket socket = new Socket(host, port)) {
            System.out.println("Connected to " + host + ":" + port);
            FileSender.sendFile(socket, file);
            System.out.println("Sent: " + file.toAbsolutePath());
        }
    }
}
