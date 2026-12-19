package dev.opslab.shortener.url;

import static org.assertj.core.api.Assertions.assertThat;

import dev.opslab.shortener.TestcontainersConfiguration;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;

// Runs the real app against a real Postgres in Docker (Testcontainers). No mocks for the DB.
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ShortUrlApiTest {

    @Autowired Environment env;

    private final HttpClient http = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NEVER).build();

    private String base() {
        return "http://localhost:" + env.getProperty("local.server.port");
    }

    private HttpResponse<String> post(String json) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create(base() + "/api/urls"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create(base() + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void shortenRedirectAndCountHits() throws Exception {
        var created = post("{\"url\":\"https://example.com/hello\"}");
        assertThat(created.statusCode()).isEqualTo(201);
        String code = created.body().replaceAll(".*\"code\":\"([^\"]+)\".*", "$1");

        var redirect = get("/" + code);
        assertThat(redirect.statusCode()).isEqualTo(302);
        assertThat(redirect.headers().firstValue("Location")).hasValue("https://example.com/hello");

        assertThat(get("/api/urls/" + code).body()).contains("\"hits\":1");
    }

    @Test
    void rejectsNonHttpUrls() throws Exception {
        assertThat(post("{\"url\":\"javascript:alert(1)\"}").statusCode()).isEqualTo(400);
    }

    @Test
    void unknownCodeIs404() throws Exception {
        assertThat(get("/doesNotExist").statusCode()).isEqualTo(404);
    }

    @Test
    void healthEndpointIsUp() throws Exception {
        assertThat(get("/actuator/health").body()).contains("UP");
    }

    @Test
    void architecturePageIsServedAtRoot() throws Exception {
        var page = get("/");
        assertThat(page.statusCode()).isEqualTo(200);
        assertThat(page.body()).contains("URL shortener architecture", "What I learned");
    }
}
