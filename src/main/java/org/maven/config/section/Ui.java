package org.maven.config.section;

/**
 * Запись настроек интерфейса приложения
 *
 * @param window             Настройки локального окна на ПК-сервере
 * @param defaultTheme       Тема оформления по умолчанию (например, "tl3-medieval")
 * @param maxChatDomMessages Лимит одновременно отрисованных сообщений в ленте (защита от перегрузки DOM)
 */
public record Ui(WindowConfig window, String defaultTheme, int maxChatDomMessages) {
    // ======================== DEFAULT CONSTANTS ========================
    public static final String DEFAULT_THEME = "tl3-medieval";
    public static final int DEFAULT_MAX_CHAT_DOM = 20;
    public static final int MIN_CHAT_DOM = 20;
    // ===================================================================

    public Ui {
        if (window == null) window = WindowConfig.defaults();
        if (defaultTheme == null || defaultTheme.isBlank()) defaultTheme = DEFAULT_THEME;
        if (maxChatDomMessages < MIN_CHAT_DOM) maxChatDomMessages = DEFAULT_MAX_CHAT_DOM;
    }

    public static Ui defaults() {
        return new Ui(WindowConfig.defaults(), DEFAULT_THEME, DEFAULT_MAX_CHAT_DOM);
    }

    /**
     * Параметры нативного окна запускаемого на ПК-сервере (Desktop)
     */
    public record WindowConfig(String title, int width, int height, boolean enableDevMode) {
        // ======================== DEFAULT CONSTANTS ========================
        public static final String DEFAULT_TITLE = "Leonardo Codex";
        public static final int DEFAULT_MIN_WIDTH = 800;
        public static final int DEFAULT_MIN_HEIGHT = 600;
        public static final boolean DEFAULT_DEV_MODE = false;
        // ===================================================================

        public WindowConfig {
            if (title == null || title.isBlank()) title = DEFAULT_TITLE;
            if (width < DEFAULT_MIN_WIDTH) width = DEFAULT_MIN_WIDTH;
            if (height < DEFAULT_MIN_HEIGHT) height = DEFAULT_MIN_HEIGHT;
        }

        public static WindowConfig defaults() {
            return new WindowConfig(DEFAULT_TITLE, DEFAULT_MIN_WIDTH, DEFAULT_MIN_HEIGHT, DEFAULT_DEV_MODE);
        }
    }
}
