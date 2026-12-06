package org.maven.network.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.maven.config.section.Network;
import org.maven.network.client.access.ConnectionGuard;

import java.util.Arrays;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ConnectionGuardTest {
    private ConnectionGuard guard;

    /** Создается свежий экземпляр с лимитом в 2 устройства перед каждым тестом*/
    @BeforeEach
    void setUp() {
        guard = new ConnectionGuard(new Network(8080, 2, 20, 1, true));
    }

    /** Проверка реакции конструктора на отсутствие настроек*/
    @Test
    void invalidConstructor() {
        assertThrows(IllegalArgumentException.class, () -> new ConnectionGuard(null));
    }

    /** Проверка токена на правильность генерации и допуск неправильных токенов*/
    @Test
    void generateAndAllowToken() {
        String token = guard.generateToken();

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertTrue(guard.isAllowed(token));

        assertFalse(guard.isAllowed(null));
        assertFalse(guard.isAllowed(""));
        assertFalse(guard.isAllowed("   "));
        assertFalse(guard.isAllowed("random-invalid-token"));
    }

    /** Проверка поведения системы при превышении лимита токенов*/
    @Test
    void enforceMaxTrustedDevicesLimit() {
        String first = guard.generateToken();
        String second = guard.generateToken();
        String third = guard.generateToken(); // Должен упереться в лимит 2

        assertNotNull(first);
        assertNotNull(second);
        assertNull(third);
        assertEquals(2, guard.getTrustedTokensSnapshot().size());
    }

    /** Проверка возможности удаления токенов*/
    @Test
    void revokeAccess() {
        String token = guard.generateToken();
        assertTrue(guard.isAllowed(token));

        assertTrue(guard.revokeAccess(token));
        assertFalse(guard.isAllowed(token));

        // Повторный отзыв и отзыв пустоты должны возвращать false
        assertFalse(guard.revokeAccess(token));
        assertFalse(guard.revokeAccess(null));
        assertFalse(guard.revokeAccess(""));
    }

    /** Проверка достоверности и иммутабельности списка токенов */
    @Test
    void loadAndSnapshotIsolation() {
        // Передаём список с мусором и превышением лимита (лимит = 2)
        guard.loadTrustedTokens(Arrays.asList("token-1", null, "", "   ", "token-2", "token-3"));

        Set<String> snapshot = guard.getTrustedTokensSnapshot();

        assertEquals(2, snapshot.size());
        assertTrue(snapshot.contains("token-1"));
        assertTrue(snapshot.contains("token-2"));
        assertFalse(snapshot.contains("token-3"));

        // Проверяем, что снимок нельзя изменить извне
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add("hacked-token"));
    }

    /** Тест поведения при многопоточной обработке сигналов*/
    @Test
    void concurrentTokenGenerationRespectsLimit() throws InterruptedException {
        int threadsCount = 20;
        java.util.concurrent.CountDownLatch startSignal = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch doneSignal = new java.util.concurrent.CountDownLatch(threadsCount);
        java.util.List<String> issuedTokens = java.util.Collections.synchronizedList(new java.util.ArrayList<>());

        try (java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newFixedThreadPool(threadsCount)) {
            for (int i = 0; i < threadsCount; i++) {
                executor.submit(() -> {
                    try {
                        startSignal.await(); // Все 20 потоков ждут у стартовой черты
                        String token = guard.generateToken();
                        if (token != null) {
                            issuedTokens.add(token);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        doneSignal.countDown();
                    }
                });
            }

            startSignal.countDown(); // Одновременный выстрел стартового пистолета для всех 20 потоков
            doneSignal.await();      // Ждём, пока все 20 потоков отработают
        }

        assertEquals(2, issuedTokens.size());
        assertEquals(2, guard.getTrustedTokensSnapshot().size());
    }

}