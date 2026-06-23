package Network;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class FileReceiver {
    public static Path receiveToDirectory(Socket socket, Path outputDir) throws IOException {
        Objects.requireNonNull(socket, "socket");
        Objects.requireNonNull(outputDir, "outputDir");
        if (!Files.exists(outputDir)) {
            Files.createDirectories(outputDir);
        }

        DataInputStream in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));

        // Protocol: [UTF filename][long size][bytes...]
        String fileName = in.readUTF();
        long fileSize = in.readLong();
        if (fileSize < 0) throw new EOFException("Negative file size");

        Path target = outputDir.resolve(fileName).normalize();
        // Prevent path traversal
        if (!target.getParent().equals(outputDir)) {
            throw new IOException("Invalid filename: path traversal detected");
        }

        try (OutputStream out = new BufferedOutputStream(Files.newOutputStream(target))) {
            byte[] buffer = new byte[64 * 1024];
            long remaining = fileSize;
            while (remaining > 0) {
                int toRead = (int) Math.min(buffer.length, remaining);
                int read = in.read(buffer, 0, toRead);
                if (read == -1) throw new EOFException("Unexpected end of stream");
                out.write(buffer, 0, read);
                remaining -= read;
            }
        }

        return target;
    }
}
