package tweet_audit.projcect;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import tweet_audit.projcect.config.AppProperties;
import tweet_audit.projcect.parser.ArchiveParser;
import tweet_audit.projcect.processor.TweetProcessor;

import java.nio.file.Path;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
@ComponentScan(basePackages = "tweet_audit.projcect")
public class ProjcectApplication implements CommandLineRunner {

    private final ArchiveParser parser;
    private final TweetProcessor processor;

    public ProjcectApplication(ArchiveParser parser, TweetProcessor processor) {
        this.parser = parser;
        this.processor = processor;
    }

    public static void main(String[] args) {
        SpringApplication.run(ProjcectApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        if (args.length == 0 || !"analyze".equals(args[0])) {
            System.out.println("Usage: java -jar app.jar analyze <path-to-tweets.js>");
            return;
        }

        Path archive = Path.of(args.length > 1 ? args[1] : "data/tweets.js");
        var tweets = parser.parse(archive);
        System.out.println("Loaded " + tweets.size() + " tweets");

        processor.process(tweets);
    }
}