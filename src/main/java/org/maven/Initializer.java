package org.maven;

import org.maven.config.ConfigManager;
import org.maven.core.state.World;
import org.maven.network.Metrics;
import org.maven.network.agents.flow.TurnCoordinator;
import org.maven.network.client.access.ConnectionGuard;
import org.maven.network.client.access.KeyGenerator;
import org.maven.network.client.gateway.WebGateway;
import org.maven.network.client.gateway.socket.SocketGateway;
import org.maven.render.Window;
import org.maven.util.design.writer.Logger;
import org.maven.util.design.writer.WriterConsole;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Односторонний скрипт жизненного цикла программы
 */
public class Initializer {
    private static final Path DEFAULT_PATH_CONFIG = Path.of("configs/config.json");

    /**
     * Запускает жизненный цикл программы
     * @param args Аргументы точки входа
     */
    public void start(String[] args) {
        ObjectMapper mapper  = new ObjectMapper();
        ConfigManager config = new ConfigManager(DEFAULT_PATH_CONFIG, mapper);

        try {
            World worldState = new World();
            ConnectionGuard guard = new ConnectionGuard(config.getSettings().network());
            KeyGenerator.load(guard, config.getSettings(), mapper);

            // Если это первый запуск и токенов ещё нет — создаём и сохраняем на диск первый ключ
            Path clientCfgPath = config.getSettings().storage().dirClientSettings();
            String hostToken;
            if (guard.getTrustedTokensSnapshot().isEmpty()) {
                hostToken = KeyGenerator.issueToken(guard, config.getSettings(), mapper);
                WriterConsole.printLog("Создан первичный ключ доступа: " + hostToken);
            } else {
                hostToken = guard.getTrustedTokensSnapshot().iterator().next();
                WriterConsole.printLog("Загружено доверенных ключей: " + guard.getTrustedTokensSnapshot().size());
            }

            if (hostToken != null && Files.notExists(clientCfgPath)) {
                Files.createDirectories(clientCfgPath.getParent());
                String initClientJson = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(Map.of(
                        "token", hostToken,
                        "serverIp", "127.0.0.1",
                        "serverPort", String.valueOf(config.getSettings().network().serverPort()),
                        "encryption", config.getSettings().network().encryptionEnabled(),
                        "devMode", config.getSettings().ui().window().enableDevMode()
                ));
                Files.writeString(clientCfgPath, initClientJson);
            }

            SocketGateway socketGateway = new SocketGateway(config.getSettings().network(), mapper, guard, worldState);
            TurnCoordinator turnCoordinator = new TurnCoordinator(config, socketGateway, worldState, mapper);
            socketGateway.setPacketListener(turnCoordinator::handlePacket);
            socketGateway.setConnectListener(turnCoordinator::onClientConnected);

            WebGateway gateway = new WebGateway();
            gateway.start(config, guard, socketGateway, mapper);
            Runtime.getRuntime().addShutdownHook(new Thread(gateway::stop));

            Window window = new Window();
            window.open(config.getSettings()); // Waiting process

            // Когда окно закрывается, останавливаем сервер и печатаем итог телеметрии сессии
            turnCoordinator.shutdown();
            gateway.stop();
            var m = Metrics.snapshot();
            WriterConsole.printLog(String.format(
                    "Итог сессии: WS (вх: %s / исх: %s), Блок: %s, Спам: %s, Битых: %s | HTTP ср: %s мс",
                    m.get("wsIn"), m.get("wsOut"), m.get("blocked"), m.get("rateLimited"), m.get("badPackets"), m.get("httpAvgMs")
            ));
        } catch (Throwable error) {
            Logger.error(config.getSettings(), error);
        }
        System.exit(0); // Защита от зомби процесса
    }
}
