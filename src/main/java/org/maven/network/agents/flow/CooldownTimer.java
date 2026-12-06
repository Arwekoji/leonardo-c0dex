package org.maven.network.agents.flow;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Контроль задержек (кулдаунов) между запросами для каждого слота агента
 */
public class CooldownTimer {
    private final Map<String, Long> lastReplyTimestamps = new ConcurrentHashMap<>();

    /**
     * Выдерживает оставшееся время паузы перед новым запросом, если кулдаун ещё не прошёл
     */
    public void awaitReady(String slotKey, int cooldownSec) {
        if (cooldownSec <= 0) return;
        Long lastMs = lastReplyTimestamps.get(slotKey);
        if (lastMs == null) return;

        long waitMs = (cooldownSec * 1000L) - (System.currentTimeMillis() - lastMs);
        if (waitMs > 0) {
            try {
                Thread.sleep(waitMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Фиксирует момент успешного получения ответа
     */
    public void markDone(String slotKey) {
        lastReplyTimestamps.put(slotKey, System.currentTimeMillis());
    }

    public void resetAll() {
        lastReplyTimestamps.clear();
    }
}
