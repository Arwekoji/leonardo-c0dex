package org.maven.network.model;

import io.javalin.websocket.WsContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.maven.config.section.Network;
import org.maven.network.client.format.Session;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Набор модульных тестов для проверки паспорта подключённой сессии (ClientSession).
 * Использует Mockito для имитации сетевого контекста Javalin (WsContext) и сессии Jetty.
 */
public class ClientSessionTest {

    private Network config;
    private WsContext mockWsContext;
    private org.eclipse.jetty.websocket.api.Session mockJettySession;
    private Session clientSession;

    @BeforeEach
    void setUp() throws Exception {
        // Лимит 3 сообщения в секунду для удобной проверки границы спама
        config = new Network(8080, 10, 3, 1, true);

        // Создаём моки (управляемые пустышки) сетевого контекста Javalin и сессии Jetty
        mockWsContext = mock(WsContext.class);
        mockJettySession = mock(org.eclipse.jetty.websocket.api.Session.class);

        // Записываем mockJettySession в final-поле wsContext.session, чтобы работало wsContext.session.isOpen()
        Field sessionField = WsContext.class.getField("session");
        sessionField.setAccessible(true);
        sessionField.set(mockWsContext, mockJettySession);

        // По умолчанию имитируем, что вкладка браузера открыта
        when(mockJettySession.isOpen()).thenReturn(true);

        clientSession = new Session("device-token-123", config, mockWsContext);
    }

    /**
     * ТЕСТ 1: Отрицательный сценарий (Защита конструктора от кривых аргументов).
     * Крайние случаи:
     * 1) deviceToken равен null, пустой строке "" или пробелам "   "
     * 2) config равен null
     * 3) wsContext равен null
     * Приём: assertThrows проверяет выброс IllegalArgumentException.
     */
    @Test
    void invalidConstructorArgumentsThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new Session(null, config, mockWsContext));
        assertThrows(IllegalArgumentException.class, () -> new Session("", config, mockWsContext));
        assertThrows(IllegalArgumentException.class, () -> new Session("   ", config, mockWsContext));
        assertThrows(IllegalArgumentException.class, () -> new Session("valid-token", null, mockWsContext));
        assertThrows(IllegalArgumentException.class, () -> new Session("valid-token", config, null));
    }

    /**
     * ТЕСТ 2: Положительный сценарий (Корректная инициализация полей паспорта).
     * Проверяет сохранение deviceToken и автогенерацию уникального непустого uuid сессии.
     */
    @Test
    void validCreationInitializesFields() {
        assertEquals("device-token-123", clientSession.getDeviceToken());
        assertNotNull(clientSession.getUuid());
        assertFalse(clientSession.getUuid().isBlank());
    }

    /**
     * ТЕСТ 3: Положительный и отрицательный сценарии антифлуда (Порог сообщений в секунду).
     * Крайние случаи:
     * - Граничное значение: 3-е сообщение при лимите 3 проходит (true).
     * - Превышение лимита: 4-е и 5-е сообщения в ту же секунду блокируются (false).
     */
    @Test
    void checkSpamRateBlocksExcessMessagesWithinOneSecond() {
        assertTrue(clientSession.checkSpamRate(), "1-е сообщение должно пройти");
        assertTrue(clientSession.checkSpamRate(), "2-е сообщение должно пройти");
        assertTrue(clientSession.checkSpamRate(), "3-е сообщение (ровно по лимиту) должно пройти");

        assertFalse(clientSession.checkSpamRate(), "4-е сообщение должно считаться спамом");
        assertFalse(clientSession.checkSpamRate(), "5-е сообщение должно считаться спамом");
    }

    /**
     * ТЕСТ 4: Положительный сценарий сброса счётчика антифлуда после паузы.
     * Крайний случай:
     * - После блокировки за спам клиент выжидает > 1000 мс, окно сбрасывается,
     * и следующее сообщение снова проходит (true).
     * Приём: Thread.sleep(1050) имитирует реальную паузу в 1.05 секунды.
     */
    @Test
    void checkSpamRateResetsAfterOneSecondWindow() throws InterruptedException {
        assertTrue(clientSession.checkSpamRate());
        assertTrue(clientSession.checkSpamRate());
        assertTrue(clientSession.checkSpamRate());
        assertFalse(clientSession.checkSpamRate()); // Упёрлись в потолок

        Thread.sleep(1050);

        assertTrue(clientSession.checkSpamRate(), "После паузы > 1 сек счётчик должен сброситься");
    }

    /**
     * ТЕСТ 5: Положительный и отрицательный сценарии отправки сообщений (send).
     * Крайние случаи:
     * 1) Отправка валидного JSON при открытом соединении -> вызывается wsContext.send(...) ровно 1 раз.
     * 2) Передача null при открытом соединении -> игнорируется (send не вызывается).
     * 3) Отправка при закрытой вкладке (isOpen == false) -> в закрытый сокет ничего не отправляется.
     * Приём: Mockito verify(..., times(N)) и verifyNoInteractions(...) проверяют вызовы методов.
     */
    @Test
    void sendRespectsOpenStateAndIgnoresNull() {
        // 1. Положительный сценарий: канал открыт, валидный JSON отправляется
        clientSession.send("{\"event\":\"PING\"}");
        verify(mockWsContext, times(1)).send("{\"event\":\"PING\"}");

        // 2. Крайний случай: null игнорируется
        clientSession.send(null);
        verifyNoMoreInteractions(mockWsContext);

        // 3. Отрицательный сценарий: вкладка закрыта, отправка не происходит
        when(mockJettySession.isOpen()).thenReturn(false);
        clientSession.send("{\"event\":\"AFTER_CLOSE\"}");
        verifyNoMoreInteractions(mockWsContext);
    }

    /**
     * ТЕСТ 6: Положительный и крайний сценарии принудительного закрытия (disconnect).
     * Проверяет, что closeSession() вызывается только когда соединение действительно открыто.
     */
    @Test
    void disconnectClosesOpenSessionSafely() {
        // 1. Положительный: соединение открыто -> closeSession() вызывается 1 раз
        clientSession.disconnect();
        verify(mockWsContext, times(1)).closeSession();

        // 2. Крайний случай: соединение уже закрыто -> повторный disconnect() ничего не делает
        when(mockJettySession.isOpen()).thenReturn(false);
        clientSession.disconnect();
        verifyNoMoreInteractions(mockWsContext);
    }
}
