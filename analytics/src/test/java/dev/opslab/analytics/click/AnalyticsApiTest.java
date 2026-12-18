package dev.opslab.analytics.click;

import static org.assertj.core.api.Assertions.assertThat;

import dev.opslab.analytics.TestcontainersConfiguration;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AnalyticsApiTest {

    @Autowired Environment env;
    private final HttpClient http = HttpClient.newHttpClient();

    private String base() { return "http://localhost:" + env.getProperty("local.server.port"); }

    private HttpResponse<String> post(String json) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create(base() + "/api/clicks"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private String get(String path) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create(base() + path)).build(),
                HttpResponse.BodyHandlers.ofString()).body();
    }

    @Test
    void recordsClicksAndAggregatesThem() throws Exception {
        String chromeMobile = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/131.0 Mobile Safari/537.36";
        assertThat(post("{\"code\":\"abc1234\",\"userAgent\":\"" + chromeMobile
                + "\",\"referrer\":\"https://www.twitter.com/some/post?secret=1\"}").statusCode()).isEqualTo(202);
        assertThat(post("{\"code\":\"abc1234\",\"userAgent\":\"curl/8.5.0\"}").statusCode()).isEqualTo(202);

        String stats = get("/api/stats?days=7");
        assertThat(stats).contains("\"totalClicks\":2", "\"Chrome\":1", "\"Script\":1",
                "\"mobile\":1", "\"bot\":1", "\"twitter.com\":1", "\"(direct)\":1", "\"abc1234\":2");
        assertThat(stats).doesNotContain("secret"); // only the referrer host is kept (privacy)
    }

    @Test
    void rejectsClickWithoutCode() throws Exception {
        assertThat(post("{\"userAgent\":\"x\"}").statusCode()).isEqualTo(400);
    }

    @Test
    void dashboardIsServed() throws Exception {
        assertThat(get("/")).contains("click analytics");
    }
}
