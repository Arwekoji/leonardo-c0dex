package org.maven.core.state;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Данные о текущем мире и генератор многослойных идентификаторов сущностей
 */
public class World {
    private final AtomicLong turnGlobal = new AtomicLong(1L);
    private final ConcurrentHashMap<Long, AtomicLong> idCounters = new ConcurrentHashMap<>();

    public long nextTurn() {
        return turnGlobal.incrementAndGet();
    }

    public long currentTurn() {
        return turnGlobal.get();
    }

    /**
     * Выдаёт следующий уникальный 53-битный dataId (1 — резерв под синглтоны, новые сущности идут с 2)
     */
    public long allocateId(int modIndex, EntityId.Domain domain, int category) {
        long bucketKey = ((long) modIndex << 16) | ((long) domain.code() << 8) | category;
        AtomicLong seq = idCounters.computeIfAbsent(bucketKey, k -> new AtomicLong(1L));
        return EntityId.pack(modIndex, domain, category, seq.incrementAndGet());
    }

    public long allocateCoreId(EntityId.Domain domain, int category) {
        return allocateId(0, domain, category);
    }
}
