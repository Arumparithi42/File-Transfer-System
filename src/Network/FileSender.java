package Network;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileSender {
    public static void sendFile(Socket socket, Path file) throws IOException {
        if (!Files.exists(file) || !Files.isRegularFile(file)) {
            throw new FileNotFoundException("File not found: " + file);
        }

        long size = Files.size(file);
        String fileName = file.getFileName().toString();

        DataOutputStream out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
        // Protocol: [UTF filename][long size][bytes...]
        out.writeUTF(fileName);
        out.writeLong(size);

        try (InputStream in = new BufferedInputStream(Files.newInputStream(file))) {
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
        }
        out.flush();
    }
}
