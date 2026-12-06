package org.maven.network.client.access;

import org.maven.config.section.Network;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Функция, отвечающая за допуск внешних соединений к серверу и организацию разрешений
 */
public class ConnectionGuard {
    private final Network config;
    private final Map<String, String> trustedTokens = new ConcurrentHashMap<>(); // Реестр постоянных токенов UUID доверенных устройств. Хранится на диске

    /**
     * Базовый конструктор
     *
     * @param config Сетевые настройки приложения
     */
    public ConnectionGuard(Network config) {
        if (config == null)
            throw new IllegalArgumentException("Конфигурация сети не может быть null");
        if (config.maxTrustedDevices() <= 0 || config.maxTrustedDevices() > 256)
            throw new IllegalArgumentException("Неверное число разрешенных устройств");

        this.config = config;
    }

    /**
     * Создает токен-ключ для подключения (Передается вручную по безопасным каналам) в списке разрешенных, пока допускает лимит
     *
     * @return Новый токен для подключения
     */
    public synchronized String generateToken() { // synchronized - Означает, что одновременно может обрабатываться лишь 1 запрос
        if (config.maxTrustedDevices() <= trustedTokens.size())
            return null;

        String newToken = UUID.randomUUID().toString();
        trustedTokens.put(PacketCipher.getTokenId(newToken), newToken);
        return newToken;
    }

    /**
     * Проверяет входящие подключения на наличие в списке разрешенных (После оформления всех коннектов в начале сессии)
     *
     * @param token Ключ, присланный клиентом при попытке входа (сверяется с реестром выданных токенов)
     * @return true, если ключ найден в реестре доверенных устройств
     */
    public boolean isAllowed(String token) { // synchronized не нужен, т.к. условия проверки не меняются внутри метода
        if (token == null || token.isBlank())
            return false; // Выброс исключения в сетевом коде открывает дыру для DDoS. Поэтому только молчаливый выход

        return trustedTokens.containsKey(token);
    }

    /**
     * Запрет выбранному токену на дальнейшее подключение
     *
     * @param token Токен, который нужно запретить
     * @return Успешность запрета токена
     */
    public boolean revokeAccess(String token) {
        if (token == null || token.isBlank())
            return false;

        return trustedTokens.remove(PacketCipher.getTokenId(token)) != null;
    }

    public String resolveToken(String tokenId) {
        if (tokenId == null || tokenId.isBlank())
            return null;
        return trustedTokens.get(tokenId);
    }

    // Collection - Это одновременно и List и Set и Queue. По правилу оформления лучше делать вход более универсальным

    /**
     * Загружает извне (Не определено откуда) список ранее сохраненных разрешенных устройств/токенов
     *
     * @param savedTokens Список сохраненных устройств
     */
    public synchronized void loadTrustedTokens(Collection<String> savedTokens) {
        if (savedTokens == null)
            return;

        for (String token : savedTokens) {
            if (config.maxTrustedDevices() <= trustedTokens.size())
                break;

            if (token != null && !token.isBlank())
                trustedTokens.put(PacketCipher.getTokenId(token), token);
        }
    }

    /**
     * Отдает наружу копию актуального списка разрешенных токенов
     *
     * @return Копия списка разрешенных токенов из оперативной памяти
     */
    public Set<String> getTrustedTokensSnapshot() {
        return Set.copyOf(trustedTokens.values());
    }
}

    /* Set/Map - Семейства аналогов списков, хранящих данные хаотично, но с быстрым поиском по содержимому, а не по индексу.
    Map - добавляет ключ, по которому можно искать

    Hash* - Быстрый поиск О(1), однопоточный, хаотичное хранение
    LinkedHash* - Сохраняет порядок добавления
    Tree* - Всегда сортирует ключи
    ConcurrentHashMap - Только Map. Многопоточный, Быстрый поиск О(1). Минусы: Не хранит null и тяжелее, чем Hash*
     */