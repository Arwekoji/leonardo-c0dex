package org.maven.network.agents.format;

import java.util.List;

/**
 * Запрос к ИИ-агенту для одного игрового цикла
 *
 * @param roleId         Идентификатор роли (narrator, mechanic, director, critic)
 * @param systemPrompt   Системная инструкция роли
 * @param userMessage    Текущий ввод игрока или сводка от других агентов
 * @param history        Краткий контекст предыдущих реплик (если мост без внутренней памяти)
 * @param resetChat      Нужно ли начать новый чистый диалог перед отправкой
 * @param injectSystem   Вклеить ли системный промпт в первое сообщение нового чата
 */
public record Prompt(
        String roleId,
        String systemPrompt,
        String userMessage,
        List<String> history,
        boolean resetChat,
        boolean injectSystem
) {
    public String buildMergedMessage() {
        if (injectSystem && systemPrompt != null && !systemPrompt.isBlank()) {
            return "[SYSTEM INSTRUCTION]\n" + systemPrompt.trim() + "\n\n[REQUEST]\n" + userMessage;
        }
        return userMessage;
    }
}
