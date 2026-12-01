package tweet_audit.projcect.storage;

import org.springframework.stereotype.Component;
import tweet_audit.projcect.model.AnalysisResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

@Component
public class CsvResultWriter {
    private final Path output = Path.of("data/flagged_tweets.csv");

    public void append(List<AnalysisResult> results, String username) throws IOException {
        if (results.isEmpty()) {
            return;
        }
        Files.createDirectories(output.getParent());
        boolean exists = Files.exists(output);

        try (var writer = Files.newBufferedWriter(output,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (!exists) {
                writer.write("tweet_url,deleted,reason\n");
            }
            for (var r : results) {
                writer.write("%s,false,\"%s\"%n".formatted(
                        r.tweet().url(username),
                        r.reason().replace("\"", "\"\"")));
            }
        }
    }
}
