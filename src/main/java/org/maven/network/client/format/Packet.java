package org.maven.network.client.format;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.concurrent.atomic.AtomicBoolean;

/** Бланки сообщений для вебсокета */
public interface Packet {

    static void validateArguments(long worldVersion, long dataId, Enum<?> event) { // Enum<?> - это абстрактный класс, а не интерфейс
        if (worldVersion <= 0L) // Отсутствующее поле превращается в 0
            throw new IllegalArgumentException("Версия мира не является допустимым числом");
        if (dataId <= 0L)
            throw new IllegalArgumentException("Не указан ID объекта для обработки");
        if (event == null)
            throw new IllegalArgumentException("Не указан тип события для обработки");
    }

    /**
     * Пакет сообщений от сервера к клиенту
     *
     * @param worldVersion Условная версия системы. Обновляется с каждым подтверждением
     * @param dataId       ID обьекта, который пытается обработать запрос
     * @param event        Тип события, действие
     * @param payload      Содержимое сообщения. Трактуется как инструкция к указанному действию
     * @param status       Статус сервера. Экономит лишние запросы, так как клиент знает всегда что стало с сервером ПОСЛЕ этого сообщения
     */
    record FromServer(long worldVersion, long dataId, Event event, Object payload, ServerStatus status) implements Packet {
        public enum Event {ERROR, STATUS, STATE_UPDATE, SNAPSHOT}

        public enum ServerStatus {
            IDLE, BUSY;

            public static ServerStatus fromAtomicBool(AtomicBoolean isBusy) {
                return isBusy.get() ? BUSY : IDLE;
            }
        }

        /** Компактный защитный конструктор */
        public FromServer {
            validateArguments(worldVersion, dataId, event);
            if (status == null)
                throw new IllegalArgumentException("ServerStatus: Поле обязательно к заполнению");
        }

        public static FromServer status(long worldVersion, long dataId, AtomicBoolean serverStatus) {
            return new FromServer(worldVersion, dataId, Event.STATUS, null, ServerStatus.fromAtomicBool(serverStatus));
        }

        public static FromServer error(long worldVersion, long dataId, String alarmText, AtomicBoolean serverStatus) {
            return new FromServer(worldVersion, dataId, Event.ERROR, alarmText, ServerStatus.fromAtomicBool(serverStatus));
        }

        public static FromServer message(long worldVersion, long dataId, Event event, Object payload, AtomicBoolean serverStatus) {
            return new FromServer(worldVersion, dataId, event, payload, ServerStatus.fromAtomicBool(serverStatus));
        }
    }

    /**
     * Пакет сообщений от клиента к серверу
     *
     * @param worldVersion Условная версия системы. Обновляется с каждым подтверждением и начинается с 1. Для первичного формирования берется серверная переменная
     * @param dataId       ID обьекта, который пытается обработать запрос
     * @param event        Тип события, действие
     * @param payload      Содержимое сообщения. Трактуется как инструкция к указанному действию
     */
    @JsonIgnoreProperties(ignoreUnknown = true) // Игнорировать неизвестные поля
    record FromClient(long worldVersion, long dataId, Event event, Object payload) implements Packet {
        public enum Event {ERROR, PLAYER_TURN, ACKNOWLEDGMENT, SYNC_REQUEST}

        /** Компактный защитный конструктор */
        public FromClient {
            validateArguments(worldVersion, dataId, event);
            if (payload == null && (event == Event.PLAYER_TURN || event == Event.ERROR))
                throw new IllegalArgumentException("Payload: Поле обязательно к заполнению");
        }

        /* Фабричные конструкторы для пакетов от клиента не имеют смысла - они формируются не на сервере, а только трактуются */
    }
}
