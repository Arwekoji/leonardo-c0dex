package org.maven.network.client.format;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.maven.core.state.EntityId;

import java.util.concurrent.atomic.AtomicBoolean;

/** Бланки сообщений для вебсокета */
public interface Packet {

    static void validateArguments(long worldVersion, long dataId, Enum<?> event) {
        if (worldVersion <= 0L)
            throw new IllegalArgumentException("Версия мира не является допустимым числом");
        if (!EntityId.isValid(dataId))
            throw new IllegalArgumentException("Некорректный или битый 53-битный ID объекта: " + dataId);
        if (event == null)
            throw new IllegalArgumentException("Не указан тип события для обработки");
    }

    record FromServer(long worldVersion, long dataId, Event event, Object payload, ServerStatus status) implements Packet {
        public enum Event {ERROR, STATUS, STATE_UPDATE, SNAPSHOT, AGENT_STATE}

        public enum ServerStatus {
            IDLE, BUSY;

            public static ServerStatus fromAtomicBool(AtomicBoolean isBusy) {
                return isBusy.get() ? BUSY : IDLE;
            }
        }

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

    @JsonIgnoreProperties(ignoreUnknown = true)
    record FromClient(long worldVersion, long dataId, Event event, Object payload) implements Packet {
        public enum Event {ERROR, PLAYER_TURN, WORLD_PULSE, SET_PACING, ROLL_COMMIT, ACKNOWLEDGMENT, SYNC_REQUEST}

        public FromClient {
            validateArguments(worldVersion, dataId, event);
            if (payload == null && (event == Event.PLAYER_TURN || event == Event.ERROR))
                throw new IllegalArgumentException("Payload: Поле обязательно к заполнению");
        }
    }
}
