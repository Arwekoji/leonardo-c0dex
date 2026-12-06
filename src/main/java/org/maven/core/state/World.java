package org.maven.core.state;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Данные о текущем мире
 */
public class World {
    private final AtomicLong turnGlobal = new AtomicLong(1L);

    public long nextTurn() {
        return turnGlobal.incrementAndGet();
    }

    public long currentTurn() {
        return turnGlobal.get();
    }
}
