package dev.opslab.analytics.click;

import java.net.URI;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business logic for clicks: what to store, and how to summarise it. No HTTP here. */
@Service
public class ClickService {

    static final int MIN_DAYS = 1;
    static final int MAX_DAYS = 90;

    private final ClickRepository repository;

    public ClickService(ClickRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void record(ClickEvent event) {
        repository.save(new Click(event.code(), Instant.now(),
                UserAgentParser.browser(event.userAgent()),
                UserAgentParser.device(event.userAgent()),
                referrerHost(event.referrer())));
    }

    @Transactional(readOnly = true)
    public Stats stats(int requestedDays) {
        // Cap the period so nobody can ask for "the last 10 years" and make the DB scan everything.
        int days = Math.max(MIN_DAYS, Math.min(requestedDays, MAX_DAYS));
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);
        return new Stats(days,
                repository.countByClickedAtGreaterThanEqual(since),
                toMap(repository.clicksPerDay(since)),
                toMap(repository.byBrowser(since)),
                toMap(repository.byDevice(since)),
                toMap(repository.topReferrers(since)),
                toMap(repository.topLinks(since)));
    }

    // PRIVACY: keep only the host ("twitter.com"), never the full referrer URL,
    // which can contain search terms, session ids or tokens.
    static String referrerHost(String referrer) {
        if (referrer == null || referrer.isBlank()) return null;
        try {
            String host = URI.create(referrer.trim()).getHost();
            return host == null ? null : host.toLowerCase(Locale.ROOT).replaceFirst("^www\\.", "");
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Map<String, Long> toMap(List<Object[]> rows) {
        Map<String, Long> m = new LinkedHashMap<>();
        for (Object[] r : rows) m.put(String.valueOf(r[0]), ((Number) r[1]).longValue());
        return m;
    }
}
