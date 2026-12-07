package org.maven.config.section;

/**
 * Запись настроек интерфейса приложения
 *
 * @param window             Настройки локального окна на ПК-сервере
 * @param defaultTheme       Тема оформления по умолчанию
 * @param maxChatDomMessages Единый лимит сообщений для основного чата и чата субагентов (минимум 10)
 * @param fontScalePercent   Масштаб всех шрифтов интерфейса в процентах (80..150)
 */
public record Ui(WindowConfig window, String defaultTheme, int maxChatDomMessages, int fontScalePercent) {
    public static final String DEFAULT_THEME = "tl3-medieval";
    public static final int DEFAULT_MAX_CHAT_DOM = 20;
    public static final int MIN_CHAT_DOM = 10;
    public static final int DEFAULT_FONT_SCALE = 100;

    public Ui {
        if (window == null) window = WindowConfig.defaults();
        if (defaultTheme == null || defaultTheme.isBlank()) defaultTheme = DEFAULT_THEME;
        if (maxChatDomMessages < MIN_CHAT_DOM) maxChatDomMessages = DEFAULT_MAX_CHAT_DOM;
        if (fontScalePercent < 80 || fontScalePercent > 150) fontScalePercent = DEFAULT_FONT_SCALE;
    }

    public static Ui defaults() {
        return new Ui(WindowConfig.defaults(), DEFAULT_THEME, DEFAULT_MAX_CHAT_DOM, DEFAULT_FONT_SCALE);
    }

    public record WindowConfig(String title, int width, int height, boolean enableFullscreen, boolean enableDevMode) {
        public static final String DEFAULT_TITLE = "Leonardo C0dex";
        public static final int DEFAULT_MIN_WIDTH = 800;
        public static final int DEFAULT_MIN_HEIGHT = 600;
        public static final boolean DEFAULT_FULLSCREEN = true;
        public static final boolean DEFAULT_DEV_MODE = false;

        public WindowConfig {
            if (title == null || title.isBlank()) title = DEFAULT_TITLE;
            if (width < DEFAULT_MIN_WIDTH) width = DEFAULT_MIN_WIDTH;
            if (height < DEFAULT_MIN_HEIGHT) height = DEFAULT_MIN_HEIGHT;
        }

        public static WindowConfig defaults() {
            return new WindowConfig(DEFAULT_TITLE, DEFAULT_MIN_WIDTH, DEFAULT_MIN_HEIGHT, DEFAULT_FULLSCREEN, DEFAULT_DEV_MODE);
        }
    }
}
