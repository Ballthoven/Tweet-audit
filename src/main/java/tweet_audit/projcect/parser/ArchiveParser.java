package tweet_audit.projcect.parser;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.springframework.stereotype.Component;
import tweet_audit.projcect.model.Tweet;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Component
public class ArchiveParser {
    private final Gson gson = new Gson();

    public List<Tweet> parse(Path archiveFile) throws IOException {
        String content = Files.readString(archiveFile);
        int start = content.indexOf('[');
        if (start < 0) {
            throw new IllegalArgumentException("Invalid archive format – no JSON array found");
        }
        JsonArray array = gson.fromJson(content.substring(start), JsonArray.class);

        List<Tweet> tweets = new ArrayList<>();
        for (JsonElement el : array) {
            JsonObject wrapper = el.getAsJsonObject();
            if (!wrapper.has("tweet")) continue;
            JsonObject tweet = wrapper.getAsJsonObject("tweet");

            String id = tweet.has("id_str") ? tweet.get("id_str").getAsString()
                    : tweet.has("id") ? tweet.get("id").getAsString() : null;
            String text = tweet.has("full_text") ? tweet.get("full_text").getAsString() : "";
            String created = tweet.has("created_at") ? tweet.get("created_at").getAsString() : "";

            if (id != null && !text.isBlank()) {
                tweets.add(new Tweet(id, text, created));
            }
        }
        return tweets;
    }
}
