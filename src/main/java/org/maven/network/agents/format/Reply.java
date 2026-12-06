package org.maven.network.agents.format;

/**
 * Ответ ИИ-агента или описание сбоя канала
 *
 * @param ok           Успешно ли получен осмысленный ответ
 * @param text         Текст ответа нейросети (при ok == true)
 * @param errorCode    Код сбоя (TIMEOUT, AUTH_ERROR, CONTENT_FILTER, DOM_MISSING, NETWORK_ERROR)
 * @param errorMessage Человекочитаемое описание ошибки для лога и телеметрии
 * @param latencyMs    Время генерации ответа в миллисекундах
 */
public record Reply(
        boolean ok,
        String text,
        String errorCode,
        String errorMessage,
        long latencyMs
) {
    public static Reply success(String text, long latencyMs) {
        return new Reply(true, text, "", "", latencyMs);
    }

    public static Reply failure(String errorCode, String errorMessage, long latencyMs) {
        return new Reply(false, "", errorCode, errorMessage, latencyMs);
    }
}
