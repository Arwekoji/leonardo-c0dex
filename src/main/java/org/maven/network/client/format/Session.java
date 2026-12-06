package org.maven.network.client.format;

import io.javalin.websocket.WsContext;
import org.maven.config.section.Network;
import org.maven.network.client.access.PacketCipher;

import javax.crypto.SecretKey;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Данные о подключенной сессии
 */
public class Session {
    private final String deviceToken; // id устройства
    private final String uuid; // id сессии/вкладки
    private final SecretKey cipherKey;
    private final String clientIp;
    // ----------------------  AntiSpam Metrics  ----------------------
    private final AtomicInteger messagesCounter = new AtomicInteger(0);
    private final AtomicLong lastTime = new AtomicLong();
    // ----------------------------------------------------------------
    //private final AtomicBoolean waitAnswer;
    private final Network config;
    private final WsContext wsContext; // Сетевой контекст, связь через Javalin и JSON пакеты

    /**
     * Базовый конструктор
     *
     * @param deviceToken Токен устройства
     * @param config      Сетевые настройки сервера
     * @param wsContext   Сетевой контекст (Обертка Javalin)
     */
    public Session(String deviceToken, Network config, WsContext wsContext) {
        if (deviceToken == null || deviceToken.isBlank())
            throw new IllegalArgumentException("Токен устройства не может быть пустым");
        if (wsContext == null)
            throw new IllegalArgumentException("WsContext не может быть null");
        if (config == null)
            throw new IllegalArgumentException("Отсутствует сетевая конфигурация");

        this.deviceToken = deviceToken;
        this.config = config;
        this.wsContext = wsContext;
        this.uuid = UUID.randomUUID().toString();
        this.cipherKey = PacketCipher.deriveKey(deviceToken);
        String ip = "127.0.0.1/localhost";
        if (wsContext.session.getRemoteSocketAddress() instanceof java.net.InetSocketAddress addr) {
            String rawIp = addr.getAddress().getHostAddress();
            if ("127.0.0.1".equals(rawIp) || "0:0:0:0:0:0:0:1".equals(rawIp) || "::1".equals(rawIp)) {
                ip = "127.0.0.1/localhost";
            } else {
                ip = rawIp;
            }
        }
        this.clientIp = ip;


        lastTime.set(System.currentTimeMillis());
    }

    /**
     * Проверка на количество сообщений в секунду
     *
     * @return false если зафиксирован спам
     */
    public boolean checkSpamRate() {
        long currentTime = System.currentTimeMillis();

        if (currentTime - lastTime.get() > 1000L) {
            lastTime.set(currentTime);
            messagesCounter.set(0);
        }

        return messagesCounter.incrementAndGet() <= config.maxMessagesPerSecond();
    }

    /**
     * Действие: Отправить клиенту сообщение
     *
     * @param jsonMessage Сообщение на языке JSON
     */
    public void send(String jsonMessage) {
        if (jsonMessage != null && wsContext.session.isOpen())
            wsContext.send(jsonMessage);
    }

    /**
     * Действие: Закрыть сессию
     */
    public void disconnect() {
        if (wsContext.session.isOpen())
            wsContext.closeSession();
    }

    public String getDeviceToken() {
        return deviceToken;
    }

    public String getUuid() {
        return uuid;
    }

    public SecretKey getCipherKey() {
        return cipherKey;
    }

    public String getClientIp() {
        return clientIp;
    }
}
