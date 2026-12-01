package tweet_audit.projcect.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app")
@Validated
public record AppProperties(
        Gemini gemini,
        Processing processing,
        @NotBlank String username
) {
    public record Gemini(
            @NotBlank String apiKey,
            String model,
            double rateLimitSeconds
    ) {}

    public record Processing(
            @Min(1) int batchSize,
            @Min(1) int concurrency
    ) {}
}
