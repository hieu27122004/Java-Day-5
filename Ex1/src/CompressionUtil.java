import java.io.*;
import java.nio.file.*;

public class CompressionUtil {
    public static Path decompressGzip(Path gzippedFile, Path targetFile) throws IOException {
        Path parent = targetFile.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        try (InputStream in = new java.util.zip.GZIPInputStream(Files.newInputStream(gzippedFile));
             OutputStream out = Files.newOutputStream(targetFile)) {
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) != -1) out.write(buf, 0, len);
        }
        return targetFile;
    }
}
