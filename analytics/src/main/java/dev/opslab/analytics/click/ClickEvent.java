package dev.opslab.analytics.click;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** What the shortener sends for every redirect. */
public record ClickEvent(@NotBlank @Size(max = 16) String code,
                         @Size(max = 1024) String userAgent,
                         @Size(max = 2048) String referrer) {}
