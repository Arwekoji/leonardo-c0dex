package org.maven.network.agents.bridges;

import org.maven.network.agents.format.Prompt;
import org.maven.network.agents.format.Reply;

import java.util.Map;

/**
 * Единый интерфейс канала связи с нейросетью (API, локальная модель, внешний браузер, скрытая вкладка)
 */
public interface Bridge {

    /**
     * Отправляет запрос в нейросеть по настройкам конкретного слота (primary или fallback)
     *
     * @param channelConfig Настройки канала из agents.json
     * @param prompt        Сформированный пакет запроса
     * @return Ответ нейросети или описание ошибки для переключения на дублёра
     */
    Reply ask(Map<String, Object> channelConfig, Prompt prompt);

    /**
     * Быстрая проверка готовности канала (доступность порта, DOM-элементов или валидность настроек)
     */
    boolean isReady(Map<String, Object> channelConfig);
}
