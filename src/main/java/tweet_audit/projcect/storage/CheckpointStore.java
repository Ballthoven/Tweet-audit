package tweet_audit.projcect.storage;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class CheckpointStore {
    private final Path path = Path.of("data/checkpoint.txt");

    public int read() throws IOException {
        if (!Files.exists(path)) {
            return 0;
        }
        return Integer.parseInt(Files.readString(path).trim());
    }

    public void write(int index) throws IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(path, String.valueOf(index));
    }
}
