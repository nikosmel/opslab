package dev.opslab.shortener.url;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {

    Optional<ShortUrl> findByCode(String code);

    boolean existsByCode(String code);

    // Atomic increment in SQL: no read-modify-write race when two redirects hit at once.
    @Modifying
    @Query("update ShortUrl s set s.hits = s.hits + 1 where s.code = :code")
    int incrementHits(String code);
}
