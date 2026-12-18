package dev.opslab.analytics.click;

import java.util.Locale;

/**
 * Turns a raw User-Agent header into a simple browser and device.
 * Deliberately tiny: real projects use a library, but this shows the idea.
 * Order matters: Edge and Opera also say "Chrome", and Chrome also says "Safari".
 */
public final class UserAgentParser {

    private UserAgentParser() {}

    public static String browser(String ua) {
        if (ua == null || ua.isBlank()) return "Unknown";
        String s = ua.toLowerCase(Locale.ROOT);
        if (s.contains("curl/") || s.contains("wget/") || s.contains("httpclient") || s.contains("python")) return "Script";
        if (s.contains("bot") || s.contains("crawler") || s.contains("spider")) return "Bot";
        if (s.contains("edg/")) return "Edge";
        if (s.contains("opr/") || s.contains("opera")) return "Opera";
        if (s.contains("firefox/")) return "Firefox";
        if (s.contains("chrome/") || s.contains("crios/")) return "Chrome";
        if (s.contains("safari/")) return "Safari";
        return "Other";
    }

    public static String device(String ua) {
        String b = browser(ua);
        if (b.equals("Script") || b.equals("Bot")) return "bot";
        if (ua == null) return "unknown";
        String s = ua.toLowerCase(Locale.ROOT);
        if (s.contains("ipad") || s.contains("tablet")) return "tablet";
        if (s.contains("mobi") || s.contains("android") || s.contains("iphone")) return "mobile";
        return "desktop";
    }
}
