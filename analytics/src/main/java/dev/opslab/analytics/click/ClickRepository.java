package dev.opslab.analytics.click;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ClickRepository extends JpaRepository<Click, Long> {

    // Each query returns rows of [label, count]. The database does the counting,
    // so we never load thousands of clicks into memory.

    @Query(value = """
            SELECT to_char(date_trunc('day', clicked_at AT TIME ZONE 'UTC'), 'YYYY-MM-DD'), count(*)
            FROM clicks WHERE clicked_at >= :since GROUP BY 1 ORDER BY 1""", nativeQuery = true)
    List<Object[]> clicksPerDay(Instant since);

    @Query("select c.browser, count(c) from Click c where c.clickedAt >= :since group by c.browser order by count(c) desc")
    List<Object[]> byBrowser(Instant since);

    @Query("select c.device, count(c) from Click c where c.clickedAt >= :since group by c.device order by count(c) desc")
    List<Object[]> byDevice(Instant since);

    @Query("""
            select coalesce(c.referrerHost, '(direct)'), count(c) from Click c where c.clickedAt >= :since
            group by coalesce(c.referrerHost, '(direct)') order by count(c) desc limit 10""")
    List<Object[]> topReferrers(Instant since);

    @Query("select c.code, count(c) from Click c where c.clickedAt >= :since group by c.code order by count(c) desc limit 10")
    List<Object[]> topLinks(Instant since);

    long countByClickedAtGreaterThanEqual(Instant since);
}
