package org.maven.config.section;

/**
 * Запись настроек логики, в т.ч. агентов
 *
 * @param browserLaunchAttempts   Число попыток опроса порта CDP после запуска браузера
 * @param browserLaunchIntervalMs Интервал между попытками опроса в миллисекундах
 */
public record Logic(int browserLaunchAttempts, int browserLaunchIntervalMs) {
    // ======================== DEFAULT CONSTANTS ========================
    public static final int DEFAULT_BROWSER_LAUNCH_ATTEMPTS = 6;
    public static final int DEFAULT_BROWSER_LAUNCH_INTERVAL_MS = 1200;
    // ===================================================================

    public Logic {
        if (browserLaunchAttempts <= 0 || browserLaunchAttempts > 30) {
            browserLaunchAttempts = DEFAULT_BROWSER_LAUNCH_ATTEMPTS;
        }
        if (browserLaunchIntervalMs < 200 || browserLaunchIntervalMs > 10000) {
            browserLaunchIntervalMs = DEFAULT_BROWSER_LAUNCH_INTERVAL_MS;
        }
    }

    public static Logic defaults() {
        return new Logic(DEFAULT_BROWSER_LAUNCH_ATTEMPTS, DEFAULT_BROWSER_LAUNCH_INTERVAL_MS);
    }
}
