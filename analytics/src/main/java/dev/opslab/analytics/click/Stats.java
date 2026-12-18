package dev.opslab.analytics.click;

import java.util.Map;

/** Totals for the dashboard. Each map is label → number of clicks, biggest first. */
public record Stats(int days, long totalClicks, Map<String, Long> perDay, Map<String, Long> browsers,
                   Map<String, Long> devices, Map<String, Long> referrers, Map<String, Long> topLinks) {}
