package tweet_audit.projcect.model;

public record AnalysisResult(Tweet tweet, boolean flagForDeletion, String reason) {

}
