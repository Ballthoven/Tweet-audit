package tweet_audit.projcect.processor;

import org.springframework.stereotype.Service;
import tweet_audit.projcect.analyzer.GeminiAnalyzer;
import tweet_audit.projcect.config.AppProperties;
import tweet_audit.projcect.model.AnalysisResult;
import tweet_audit.projcect.model.Tweet;
import tweet_audit.projcect.storage.CheckpointStore;
import tweet_audit.projcect.storage.CsvResultWriter;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Service
public class TweetProcessor {
    private final GeminiAnalyzer analyzer;
    private final CheckpointStore checkpointStore;
    private final CsvResultWriter writer;
    private final AppProperties props;

    public TweetProcessor(GeminiAnalyzer analyzer,
                          CheckpointStore checkpointStore,
                          CsvResultWriter writer,
                          AppProperties props) {
        this.analyzer = analyzer;
        this.checkpointStore = checkpointStore;
        this.writer = writer;
        this.props = props;
    }

    public void process(List<Tweet> allTweets) throws Exception {
        int start = checkpointStore.read();
        List<Tweet> remaining = allTweets.subList(Math.min(start, allTweets.size()), allTweets.size());

        System.out.printf("Processing %d remaining tweets (from index %d)%n", remaining.size(), start);

        int index = start;
        int batchSize = props.processing().batchSize();

        for (int i = 0; i < remaining.size(); i += batchSize) {
            List<Tweet> batch = remaining.subList(i, Math.min(i + batchSize, remaining.size()));

            try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
                List<Future<AnalysisResult>> futures = batch.stream()
                        .map(tweet -> executor.submit(() -> analyzer.analyze(tweet)))
                        .toList();

                List<AnalysisResult> flagged = futures.stream()
                        .map(f -> {
                            try {
                                return f.get();
                            } catch (Exception e) {
                                return new AnalysisResult(null, false, "Failed: " + e.getMessage());
                            }
                        })
                        .filter(r -> r.tweet() != null && r.flagForDeletion())
                        .toList();

                writer.append(flagged, props.username());
                index += batch.size();
                checkpointStore.write(index);

                System.out.printf("Batch done. Progress: %d / %d (flagged: %d)%n",
                        index, allTweets.size(), flagged.size());
            }
        }
        System.out.println("All done.");
    }
}