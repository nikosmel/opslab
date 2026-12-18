package dev.opslab.analytics.click;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UserAgentParserTest {

    @Test
    void detectsCommonBrowsers() {
        assertThat(UserAgentParser.browser("Mozilla/5.0 (Windows NT 10.0) Chrome/131.0 Safari/537.36 Edg/131.0")).isEqualTo("Edge");
        assertThat(UserAgentParser.browser("Mozilla/5.0 (X11; Linux x86_64; rv:133.0) Gecko/20100101 Firefox/133.0")).isEqualTo("Firefox");
        assertThat(UserAgentParser.browser("Mozilla/5.0 (iPhone; CPU iPhone OS 18_1) Version/18.1 Mobile/15E148 Safari/604.1")).isEqualTo("Safari");
        assertThat(UserAgentParser.browser(null)).isEqualTo("Unknown");
    }

    @Test
    void detectsDevices() {
        assertThat(UserAgentParser.device("Mozilla/5.0 (iPhone; CPU iPhone OS 18_1) Mobile Safari/604.1")).isEqualTo("mobile");
        assertThat(UserAgentParser.device("Mozilla/5.0 (Windows NT 10.0) Chrome/131.0")).isEqualTo("desktop");
        assertThat(UserAgentParser.device("Googlebot/2.1")).isEqualTo("bot");
    }
}
