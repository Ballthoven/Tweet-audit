package tweet_audit.projcect.analyzer;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tweet_audit.projcect.config.AppProperties;
import tweet_audit.projcect.model.AnalysisResult;
import tweet_audit.projcect.model.Tweet;

import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class GeminiAnalyzer {
    private final RestClient restClient;
    private final AppProperties props;
    private final Gson gson = new Gson();
    private final Semaphore rateLimiter;
    private final AtomicLong lastCall = new AtomicLong(0);

    public GeminiAnalyzer(RestClient geminiRestClient, AppProperties props) {
        this.restClient = geminiRestClient;
        this.props = props;
        this.rateLimiter = new Semaphore(props.processing().concurrency());
    }

    public AnalysisResult analyze(Tweet tweet) {
        try {
            rateLimiter.acquire();
            try {
                enforceRateLimit();
                return callWithRetry(tweet, 3);
            } finally {
                rateLimiter.release();
            }
        } catch (Exception e) {
            return new AnalysisResult(tweet, false, "Error: " + e.getMessage());
        }
    }

    private void enforceRateLimit() throws InterruptedException {
        long now = System.currentTimeMillis();
        long minInterval = (long) (props.gemini().rateLimitSeconds() * 1000);
        long wait = minInterval - (now - lastCall.get());
        if (wait > 0) {
            Thread.sleep(wait);
        }
        lastCall.set(System.currentTimeMillis());
    }

    private AnalysisResult callWithRetry(Tweet tweet, int attempts) throws Exception {
        Exception last = null;
        for (int i = 0; i < attempts; i++) {
            try {
                return doCall(tweet);
            } catch (Exception e) {
                last = e;
                Thread.sleep(1000L << i);
            }
        }
        throw last;
    }

    private AnalysisResult doCall(Tweet tweet) {
        String prompt = """
            Analyze this tweet. Reply YES if it contains any of the following:
            - crypto, NFT, bitcoin, money, invest, profit, scam
            - insults, stupid, idiot, hate, dumb, java
            - strong political opinions or controversial statements
            Otherwise reply NO.

            Tweet: "%s"

            Answer with exactly YES or NO followed by a short reason.
            """.formatted(tweet.text());

        //Build with Gson, then send as string
        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);

        JsonArray parts = new JsonArray();
        parts.add(part);

        JsonObject content = new JsonObject();
        content.add("parts", parts);

        JsonArray contents = new JsonArray();
        contents.add(content);

        JsonObject body = new JsonObject();
        body.add("contents", contents);

        try {
            String response = restClient.post()
                    .uri("/models/{model}:generateContent?key={key}",
                            props.gemini().model(), props.gemini().apiKey())
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .body(body.toString())          // ← send as String
                    .retrieve()
                    .body(String.class);

            JsonObject root = gson.fromJson(response, JsonObject.class);
            String text = root.getAsJsonArray("candidates")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("content")
                    .getAsJsonArray("parts")
                    .get(0).getAsJsonObject()
                    .get("text").getAsString()
                    .trim()
                    .toLowerCase();

            boolean flag = text.startsWith("yes");
            System.out.println("Gemini said: " + text);
            return new AnalysisResult(tweet, flag, text);

        } catch (Exception e) {
            System.err.println("Gemini call failed: " + e.getMessage());
            return new AnalysisResult(tweet, false, "Error: " + e.getMessage());
        }
    }
}
