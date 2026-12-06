package org.maven.config.section;

/**
 * Запись настроек параметров сети
 * @param serverPort
 * @param maxTrustedDevices Количество допустимых сохраненных соединений
 * @param maxMessagesPerSecond Максимум запросов в секунду от одного клиента
 */
public record Network(int serverPort, int maxTrustedDevices, int maxMessagesPerSecond, int maxTimeoutMinutes, boolean encryptionEnabled) {
    // ======================== DEFAULT CONSTANTS ========================
    public static final int DEFAULT_PORT = 8080;
    public static final int DEFAULT_MAX_TRUSTED_DEVICES = 256;
    public static final int DEFAULT_MAX_MESSAGES_PER_SECOND = 20;
    public static final int DEFAULT_MAX_TIMEOUT_MINUTES = 60;
    public static final boolean DEFAULT_ENCRYPTION_ENABLED = true;
    // ===================================================================
    public static final int WS_POLICY_VIOLATION = 1008; // Стандартный код WebSocket, означающий нарушение политики доступа
    public static final int MAX_RAW_MESSAGE_LENGTH = 256 * 1024; // Максимальный размер сообщений (256 кб)
    public static final String CIPHER_ALGORITHM = "AES/GCM/NoPadding";
    public static final int GCM_IV_LENGTH = 12;      // 96 бит — стандарт для GCM
    public static final int GCM_TAG_LENGTH_BITS = 128; // 16 байт защиты от подмены данных

    /**
     * Компактный защитный конструктор
     */
    public Network {
        if (serverPort <= 0 || serverPort > 65535)                    serverPort            = DEFAULT_PORT;
        if (maxTrustedDevices <= 0 || maxTrustedDevices > 256)        maxTrustedDevices     = DEFAULT_MAX_TRUSTED_DEVICES;
        if (maxMessagesPerSecond <= 0 || maxMessagesPerSecond > 250)  maxMessagesPerSecond  = DEFAULT_MAX_MESSAGES_PER_SECOND;
        if (maxTimeoutMinutes <= 0 || maxTimeoutMinutes > 1440)       maxTimeoutMinutes     = DEFAULT_MAX_MESSAGES_PER_SECOND;
    }

    /**
     * Фабричный конструктор настроек по умолчанию
     * @return Настройки по умолчанию
     */
    public static Network defaults() {
        return new Network(
                DEFAULT_PORT,
                DEFAULT_MAX_TRUSTED_DEVICES,
                DEFAULT_MAX_MESSAGES_PER_SECOND,
                DEFAULT_MAX_TIMEOUT_MINUTES,
                DEFAULT_ENCRYPTION_ENABLED
        );
    }
}