package dev.opslab.shortener.url;

import java.security.SecureRandom;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business logic for short links. Knows nothing about HTTP requests or responses. */
@Service
public class ShortUrlService {

    private static final String ALPHABET =
            "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int CODE_LENGTH = 7; // 62^7 ≈ 3.5 trillion possible codes
    private static final int MAX_ATTEMPTS = 5;

    private final ShortUrlRepository repository;
    private final AnalyticsClient analytics;
    private final String baseUrl;
    private final SecureRandom random = new SecureRandom();

    public ShortUrlService(ShortUrlRepository repository, AnalyticsClient analytics,
                           @Value("${app.base-url}") String baseUrl) {
        this.repository = repository;
        this.analytics = analytics;
        this.baseUrl = baseUrl;
    }

    // SYSTEM DESIGN NOTE: random codes + "check then insert" is simple but has a race:
    // two instances can pick the same code at the same moment. The UNIQUE constraint in
    // the database is the real guarantee. Stage 5 revisits ID generation strategies.
    @Transactional
    public ShortUrl shorten(String targetUrl) {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            String code = randomCode();
            if (!repository.existsByCode(code)) {
                return repository.save(new ShortUrl(code, targetUrl));
            }
        }
        throw new IllegalStateException("Could not generate a unique code");
    }

    /** The public short link for a code, e.g. http://localhost:8080/abc1234 */
    public String shortUrlFor(ShortUrl shortUrl) {
        return baseUrl + "/" + shortUrl.getCode();
    }

    /**
     * Someone opened a short link: count it, report it to analytics, return where to send them.
     * NOTE: the analytics call is fire-and-forget, so it never slows down or breaks a redirect.
     */
    @Transactional
    public Optional<String> resolve(String code, String userAgent, String referrer) {
        Optional<ShortUrl> found = repository.findByCode(code);
        found.ifPresent(u -> {
            repository.incrementHits(code);                      // our own per-link counter
            analytics.recordClick(code, userAgent, referrer);   // the bigger picture, in another service
        });
        return found.map(ShortUrl::getTargetUrl);
    }

    @Transactional(readOnly = true)
    public Optional<ShortUrl> stats(String code) {
        return repository.findByCode(code);
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
