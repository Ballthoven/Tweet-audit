package tweet_audit.projcect.model;

public record Tweet (String id, String text, String createdAt) {
    public String url(String username){
        return "https://x.com/" + username + "/status/" + id;    }
}
