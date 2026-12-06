package org.maven.config.section;

import java.nio.file.Path;

/**
 * Запись настроек путей IO файлов
 *
 * @param dirDataDef
 * @param dirDataMod
 */
public record Storage(
        Path dirDataDef,
        Path dirDataMod,
        Path dirLogSystem,
        Path dirLogError,
        Path dirIpMirrors,
        Path dirClientSettings,
        Path dirAgents,
        Path dirAgentDrivers) {
    // ======================== DEFAULT CONSTANTS ========================
    public static final Path DEFAULT_DATA_DEF = Path.of("data");
    public static final Path DEFAULT_DATA_MOD = Path.of("mods"); // TODO: Потом добавить систему модинга
    public static final Path DEFAULT_IP_MIRRORS_PATH = Path.of("configs/ipmirrors.json");
    public static final Path DEFAULT_CLIENT_CONFIG_DIR = Path.of("configs/client_settings.json");
    public static final Path DEFAULT_AGENTS_DIR = Path.of("configs/agents.json");
    public static final Path DEFAULT_LOG_SYSTEM_PATH = Path.of("logs/system.log");
    public static final Path DEFAULT_LOG_ERROR_PATH = Path.of("logs/errors.log");
    public static final Path DEFAULT_DRIVERS_DIR = Path.of("configs/drivers/agents");
    // ===================================================================
    public static final Path FILE_TRUSTED_TOKENS = Path.of("configs/trusted_tokens.json");
    // ========================= FRONTEND HIERARCHY ======================
    public static final Path FRONTEND_REL_CLIENT_DIR = Path.of("client");
    public static final Path FRONTEND_REL_THEMES_DIR   = Path.of("client/_shared/themes");
    public static final Path FRONTEND_FILE_APP_ICON    = DEFAULT_DATA_DEF.resolve("client/_shared/assets/app-icon.ico");
    public static final String FRONTEND_WEB_THEMES_URL = "/_shared/themes/";
    public static final String FRONTEND_DESKTOP_ENTRY_ROUTE = "/app/desktop/index.html";
    // ===================================================================


    /**
     * Компактный защитный конструктор
     */
    public Storage {
        if (dirDataDef == null) dirDataDef = DEFAULT_DATA_DEF;
        if (dirDataMod == null) dirDataMod = DEFAULT_DATA_MOD;
        if (dirIpMirrors == null) dirIpMirrors = DEFAULT_IP_MIRRORS_PATH;
        if (dirClientSettings == null) dirClientSettings = DEFAULT_CLIENT_CONFIG_DIR;
        if (dirLogSystem == null) dirLogSystem = DEFAULT_LOG_SYSTEM_PATH;
        if (dirLogError == null) dirLogError = DEFAULT_LOG_ERROR_PATH;
        if (dirAgents == null) dirAgents = DEFAULT_AGENTS_DIR;
        if (dirAgentDrivers == null) dirAgentDrivers = DEFAULT_DRIVERS_DIR;
    }

    /**
     * Фабричный конструктор настроек по умолчанию
     *
     * @return Настройки по умолчанию
     */
    public static Storage defaults() {
        return new Storage(
                DEFAULT_DATA_DEF,
                DEFAULT_DATA_MOD,
                DEFAULT_LOG_SYSTEM_PATH,
                DEFAULT_LOG_ERROR_PATH,
                DEFAULT_IP_MIRRORS_PATH,
                DEFAULT_CLIENT_CONFIG_DIR,
                DEFAULT_AGENTS_DIR,
                DEFAULT_DRIVERS_DIR);
    }
}