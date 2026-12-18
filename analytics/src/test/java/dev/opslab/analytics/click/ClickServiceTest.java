package dev.opslab.analytics.click;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

// Plain unit test: no Spring, no database. Possible now that the logic is out of the controller.
class ClickServiceTest {

    @Test
    void keepsOnlyTheReferrerHost() {
        assertThat(ClickService.referrerHost("https://www.Twitter.com/post/1?token=secret")).isEqualTo("twitter.com");
        assertThat(ClickService.referrerHost("https://news.ycombinator.com/item?id=1")).isEqualTo("news.ycombinator.com");
    }

    @Test
    void ignoresMissingOrBrokenReferrers() {
        assertThat(ClickService.referrerHost(null)).isNull();
        assertThat(ClickService.referrerHost("  ")).isNull();
        assertThat(ClickService.referrerHost("not a url")).isNull();
    }
}
