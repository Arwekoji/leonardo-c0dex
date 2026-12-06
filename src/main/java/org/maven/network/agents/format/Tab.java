package org.maven.network.agents.format;

/**
 * Описание открытой вкладки браузера с поддержкой CDP
 *
 * @param id          Внутренний ID вкладки в браузере
 * @param title       Заголовок вкладки
 * @param url         Полный URL открытой страницы
 * @param wsDebugUrl  WebSocket-адрес для управления вкладкой по протоколу CDP
 * @param endpoint    Базовый адрес порта отладки (например, http://127.0.0.1:9222)
 */
public record Tab(
        String id,
        String title,
        String url,
        String wsDebugUrl,
        String endpoint
) {
}
