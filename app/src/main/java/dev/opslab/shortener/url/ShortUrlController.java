package dev.opslab.shortener.url;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * HTTP layer only: read the request, call the service, turn the result into a response.
 * No business logic here. That lives in ShortUrlService.
 */
@RestController
public class ShortUrlController {

    // SECURITY NOTE: only http(s) targets. Without this, someone could store
    // "javascript:..." or "file://..." and turn the service into an attack vector.
    public record CreateRequest(
            @NotBlank @Size(max = 2048) @Pattern(regexp = "^https?://.+") String url) {}

    public record CreateResponse(String code, String shortUrl, String targetUrl) {}

    public record StatsResponse(String code, String targetUrl, long hits, Instant createdAt) {}

    private final ShortUrlService service;

    public ShortUrlController(ShortUrlService service) {
        this.service = service;
    }

    @PostMapping("/api/urls")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateResponse create(@Valid @RequestBody CreateRequest request) {
        ShortUrl s = service.shorten(request.url());
        return new CreateResponse(s.getCode(), service.shortUrlFor(s), s.getTargetUrl());
    }

    @GetMapping("/api/urls/{code}")
    public ResponseEntity<StatsResponse> stats(@PathVariable String code) {
        return service.stats(code)
                .map(s -> new StatsResponse(s.getCode(), s.getTargetUrl(), s.getHits(), s.getCreatedAt()))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{code:[0-9a-zA-Z]{1,16}}")
    public ResponseEntity<Void> redirect(@PathVariable String code,
            @RequestHeader(value = "User-Agent", required = false) String userAgent,
            @RequestHeader(value = "Referer", required = false) String referrer) {
        return service.resolve(code, userAgent, referrer)
                .map(url -> ResponseEntity.status(HttpStatus.FOUND).location(URI.create(url)).<Void>build())
                .orElse(ResponseEntity.notFound().build());
    }
}
