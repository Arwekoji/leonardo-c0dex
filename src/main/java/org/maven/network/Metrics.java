package org.maven.network;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/**
 * Потокобезопасное табло сетевой телеметрии и статистики ИИ-агентов (без спама в консоль)
 */
public final class Metrics {
    private static final LongAdder wsIn = new LongAdder();
    private static final LongAdder wsOut = new LongAdder();
    private static final LongAdder blocked = new LongAdder();
    private static final LongAdder rateLimited = new LongAdder();
    private static final LongAdder badPackets = new LongAdder();

    private static final LongAdder httpCount = new LongAdder();
    private static final LongAdder httpTotalMs = new LongAdder();
    private static final AtomicLong httpMaxMs = new AtomicLong(0);

    private static final LongAdder aiTurns = new LongAdder();
    private static final LongAdder aiTotalMs = new LongAdder();
    private static final LongAdder aiFallbacks = new LongAdder();

    private Metrics() {
    }

    public static void incWsIn() { wsIn.increment(); }
    public static void incWsOut() { wsOut.increment(); }
    public static void incBlocked() { blocked.increment(); }
    public static void incRateLimited() { rateLimited.increment(); }
    public static void incBadPacket() { badPackets.increment(); }

    public static void recordHttp(long durationMs) {
        httpCount.increment();
        httpTotalMs.add(durationMs);
        httpMaxMs.accumulateAndGet(durationMs, Math::max);
    }

    public static void recordAiTurn(long durationMs) {
        aiTurns.increment();
        aiTotalMs.add(durationMs);
    }

    public static void incAiFallback() { aiFallbacks.increment(); }

    public static void reset() {
        wsIn.reset();
        wsOut.reset();
        blocked.reset();
        rateLimited.reset();
        badPackets.reset();
        httpCount.reset();
        httpTotalMs.reset();
        httpMaxMs.set(0);
        aiTurns.reset();
        aiTotalMs.reset();
        aiFallbacks.reset();
    }

    public static Map<String, Object> snapshot() {
        long reqs = httpCount.sum();
        long turns = aiTurns.sum();
        return Map.of(
                "wsIn", wsIn.sum(),
                "wsOut", wsOut.sum(),
                "blocked", blocked.sum(),
                "rateLimited", rateLimited.sum(),
                "badPackets", badPackets.sum(),
                "httpAvgMs", reqs > 0 ? (httpTotalMs.sum() / reqs) : 0,
                "httpMaxMs", httpMaxMs.get(),
                "aiTurns", turns,
                "aiAvgMs", turns > 0 ? (aiTotalMs.sum() / turns) : 0,
                "aiFallbacks", aiFallbacks.sum()
        );
    }
}
