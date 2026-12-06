package org.maven.network.agents.flow;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Счётчик сообщений в текущей ветке диалога для авто-сброса контекста
 */
public class ChatCounter {
    private final Map<String, AtomicInteger> counters = new ConcurrentHashMap<>();

    /**
     * Проверяет, нужно ли начать новый чистый чат перед отправкой следующего сообщения,
     * и увеличивает счётчик.
     *
     * @param slotKey  Уникальный ключ канала (например, "narrator:primary")
     * @param maxLimit Порог сообщений до сброса (0 = не сбрасывать никогда)
     * @return true, если нужно сбросить чат и заново передать системный промпт
     */
    public boolean shouldResetAndIncrement(String slotKey, int maxLimit) {
        AtomicInteger count = counters.computeIfAbsent(slotKey, k -> new AtomicInteger(0));
        int current = count.get();

        if (current == 0) {
            count.incrementAndGet();
            return true; // Самое первое сообщение в сессии — всегда инициализируем промпт
        }

        if (maxLimit > 0 && current >= maxLimit) {
            count.set(1);
            return true;
        }

        count.incrementAndGet();
        return false;
    }

    public void resetSlot(String slotKey) {
        counters.remove(slotKey);
    }

    public void resetAll() {
        counters.clear();
    }
}
