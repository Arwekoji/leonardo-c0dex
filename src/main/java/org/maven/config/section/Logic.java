package org.maven.config.section;

/**
 * Запись настроек логики и таймаутов взаимодействия с ИИ-агентами
 */
public record Logic(
        int browserLaunchAttempts,
        int browserLaunchIntervalMs,
        int cdpConnectTimeoutMs,
        int cdpEvalTimeoutMs,
        int cdpMaxPollSeconds
) {
    public static final int DEFAULT_BROWSER_LAUNCH_ATTEMPTS = 6;
    public static final int DEFAULT_BROWSER_LAUNCH_INTERVAL_MS = 1200;
    public static final int DEFAULT_CDP_CONNECT_TIMEOUT_MS = 5000;
    public static final int DEFAULT_CDP_EVAL_TIMEOUT_MS = 25000;
    public static final int DEFAULT_CDP_MAX_POLL_SECONDS = 90;

    public Logic {
        if (browserLaunchAttempts <= 0 || browserLaunchAttempts > 30) browserLaunchAttempts = DEFAULT_BROWSER_LAUNCH_ATTEMPTS;
        if (browserLaunchIntervalMs < 200 || browserLaunchIntervalMs > 10000) browserLaunchIntervalMs = DEFAULT_BROWSER_LAUNCH_INTERVAL_MS;
        if (cdpConnectTimeoutMs < 1000 || cdpConnectTimeoutMs > 30000) cdpConnectTimeoutMs = DEFAULT_CDP_CONNECT_TIMEOUT_MS;
        if (cdpEvalTimeoutMs < 3000 || cdpEvalTimeoutMs > 120000) cdpEvalTimeoutMs = DEFAULT_CDP_EVAL_TIMEOUT_MS;
        if (cdpMaxPollSeconds < 10 || cdpMaxPollSeconds > 300) cdpMaxPollSeconds = DEFAULT_CDP_MAX_POLL_SECONDS;
    }

    public static Logic defaults() {
        return new Logic(
                DEFAULT_BROWSER_LAUNCH_ATTEMPTS,
                DEFAULT_BROWSER_LAUNCH_INTERVAL_MS,
                DEFAULT_CDP_CONNECT_TIMEOUT_MS,
                DEFAULT_CDP_EVAL_TIMEOUT_MS,
                DEFAULT_CDP_MAX_POLL_SECONDS
        );
    }
}
