package org.maven.network.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.maven.network.client.format.Packet.*;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.exc.ValueInstantiationException;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Структура тестов:
 * FromServer / FromClient (x2)
 * Отсутствие служебных полей (1). Ожидание: Должна быть ошибка (Киббез)
 * Проверка служебных полей на пустоту, кроме Server: STATUS (3)
 * Наличие важных полей + FromClient: Наличие неважных полей (2 + 1)
 *
 * Проверка обязательных полей:
 * - turnID (Всегда, х1)
 * - event (Всегда, х1)
 * Проверка необязательных полей
 */


/**
 * JUnit тесты для connection/Packet.java
 */
public class PacketTest {
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Тестирование на поступление лишних метаданных от клиента. Ожидание: Никакой реакции
     */
    @Test
    public void validClientExtraField() {
        // Подготовка данных
        String json = """
                {"turnId": 1, "event": "PLAYER_TURN", "payload": "Шаг вперёд", "extraField": 123}
                """;

        // Действие
        FromClient packet = mapper.readValue(json, FromClient.class);

        // Проверка, аналог equals, но для JUnit
        assertEquals(1L, packet.worldVersion());
        assertEquals(FromClient.Event.PLAYER_TURN, packet.event());
        assertEquals("Шаг вперёд", packet.payload());
    }

    /**
     * Тест на ловлю ошибок в сообщении, где нет важных служебных полей
     * @param invalidJson Сломанное сообщение
     */
    @ParameterizedTest
    @ValueSource(strings = {
            "{\"event\": \"PLAYER_TURN\", \"payload\": \"Шаг вперёд\"}",
            "{\"turnId\": 1, \"payload\": \"Шаг вперёд\"}"
    })
    public void invalidClientNoneField(String invalidJson) {
        // Проверка действия на вывод ошибки. Лямбда-выражение без обьявления переменной
        assertThrows(ValueInstantiationException.class, () -> mapper.readValue(invalidJson, FromClient.class));
    }

    /**
     * Тест на ловлю ошибок в сообщении, где нет важных служебных полей
     * @param invalidJson Сломанное сообщение
     */
    @ParameterizedTest
    @ValueSource(strings = {
            "{\"turnId\": 1, \"event\": \"STATUS\", \"payload\": \"UgaBuga\"}",
            "{\"turnId\": 1, \"payload\": \"UgaBuga\", \"status\": \"IDLE\"}",
            "{\"event\": \"STATUS\", \"payload\": \"UgaBuga\", \"status\": \"IDLE\"}"
    })
    public void invalidServerNoneField(String invalidJson) {
        assertThrows(ValueInstantiationException.class, () -> mapper.readValue(invalidJson, FromServer.class));
    }

    /**
     * Тест на ловлю ошибок в сообщении, где нет payload, а он нужен
     * @param event Тип события
     */
    @ParameterizedTest
    @EnumSource(value = FromClient.Event.class, names = {"PLAYER_TURN", "ERROR"})
    public void invalidClientActionNoPayload(FromClient.Event event) {
        String json = String.format("""
                {"turnId": 1, "event": "%s"}
                """, event);

        assertThrows(ValueInstantiationException.class, () -> mapper.readValue(json, FromClient.class));
    }

    /**
     * Тест на успешное прохождение сообщений, где payload не нужен
     * @param event Тип события
     */
    @ParameterizedTest
    @EnumSource(value = FromClient.Event.class, names = {"ACKNOWLEDGMENT", "SYNC_REQUEST"})
    public void validClientActionPayload(FromClient.Event event) {
        String json = String.format("""
                {"turnId": 1, "event": "%s"}
                """, event);

        FromClient packet = mapper.readValue(json, FromClient.class);

        assertNull(packet.payload());
    }

    /**
     * Тест на успешное прохождение сообщений, где payload не нужен
     */
    @Test
    public void validServerActionPayload() {
        String json = "{\"turnId\": 1, \"event\": \"STATUS\", \"status\": \"IDLE\"}";

        FromServer packet = mapper.readValue(json, FromServer.class);

        assertNull(packet.payload());
    }

    /**
     * Тест на правильную сериализацию сообщений с сервера (Проверка на правильное наименование полей и их значений)
     */
    @Test
    public void validServerFactoriesSerialization() {
        FromServer statusPacket = FromServer.status(5L, 1L, new AtomicBoolean(true));
        FromServer errorPacket = FromServer.error(5L, 1L, "Сервер занят",new AtomicBoolean(true));

        String statusJson = mapper.writeValueAsString(statusPacket);
        String errorJson = mapper.writeValueAsString(errorPacket);

        assertTrue(statusJson.contains("\"turnId\":5"));
        assertTrue(statusJson.contains("\"event\":\"STATUS\""));
        assertTrue(statusJson.contains("\"status\":\"BUSY\""));

        assertTrue(errorJson.contains("\"event\":\"ERROR\""));
        assertTrue(errorJson.contains("\"payload\":\"Сервер занят\""));
    }
}
