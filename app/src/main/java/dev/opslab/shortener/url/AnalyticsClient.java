package dev.opslab.shortener.url;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * Tells the analytics service that a click happened.
 *
 * DESIGN: "fire and forget" (graceful degradation). sendAsync returns immediately, so the
 * redirect never waits for analytics. If analytics is slow or down, we log it and lose
 * that click from the statistics, but the user still gets redirected.
 * Step 5 replaces this with a message queue so clicks are not lost.
 */
@Component
public class AnalyticsClient {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsClient.class);

    private record ClickEvent(String code, String userAgent, String referrer) {}

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(500))   // don't hang on a dead service
            .build();
    private final ObjectMapper json;
    private final URI clicksUri;

    public AnalyticsClient(ObjectMapper json, @Value("${app.analytics-url}") String analyticsUrl) {
        this.json = json;
        this.clicksUri = URI.create(analyticsUrl + "/api/clicks");
    }

    public void recordClick(String code, String userAgent, String referrer) {
        try {
            HttpRequest request = HttpRequest.newBuilder(clicksUri)
                    .timeout(Duration.ofSeconds(2))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            json.writeValueAsString(new ClickEvent(code, userAgent, referrer))))
                    .build();
            http.sendAsync(request, HttpResponse.BodyHandlers.discarding())
                    .whenComplete((response, error) -> {
                        if (error != null) {
                            log.warn("Analytics unavailable, click for {} not recorded: {}", code, error.toString());
                        } else if (response.statusCode() >= 300) {
                            log.warn("Analytics rejected click for {}: HTTP {}", code, response.statusCode());
                        }
                    });
        } catch (Exception e) {
            // Never let analytics problems break a redirect.
            log.warn("Could not send click for {}: {}", code, e.toString());
        }
    }
}
