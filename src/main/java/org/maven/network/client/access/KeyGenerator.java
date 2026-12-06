package org.maven.network.client.access;

import org.maven.config.Settings;
import org.maven.config.section.Storage;
import org.maven.util.design.writer.Logger;
import org.maven.util.design.writer.WriterFile;
import org.maven.util.service.reader.ReaderFile;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Set;

/**
 * Сервис сохранения и загрузки реестра доверенных ключей на диск
 */
public final class KeyGenerator {

    private KeyGenerator() {}

    public static void save(ConnectionGuard guard, Settings config, ObjectMapper mapper) {
        if (guard == null || config == null || mapper == null)
            return;

        try {
            WriterFile.saveJson(Storage.FILE_TRUSTED_TOKENS, guard.getTrustedTokensSnapshot(), mapper);
        } catch (Exception e) {
            Logger.error(config, e, "Ошибка сохранения реестра доверенных токенов");

        }
    }

    public static void load(ConnectionGuard guard, Settings config, ObjectMapper mapper) {
        if (guard == null || config == null || mapper == null)
            return;

        try {
            Set<String> tokens = ReaderFile.loadJson(
                    Storage.FILE_TRUSTED_TOKENS,
                    new TypeReference<Set<String>>() {},
                    mapper
            );
            if (tokens != null) {
                guard.loadTrustedTokens(tokens);
            }
        } catch (Exception e) {
            Logger.error(config, e, "Ошибка загрузки реестра доверенных токенов");
        }
    }

    /**
     * Выпускает новый пропуск, сразу сохраняет обновлённый реестр на диск и возвращает токен
     */
    public static String issueToken(ConnectionGuard guard, Settings config, ObjectMapper mapper) {
        if (guard == null || config == null || mapper == null)
            return null;

        String newToken = guard.generateToken();
        if (newToken != null) {
            save(guard, config, mapper);
        }
        return newToken;
    }

    /**
     * Отзывает пропуск и сразу обновляет файл на диске
     */
    public static boolean revokeToken(String rawToken, ConnectionGuard guard, Settings config, ObjectMapper mapper) {
        if (guard == null || config == null || mapper == null)
            return false;

        boolean removed = guard.revokeAccess(rawToken);
        if (removed) {
            save(guard, config, mapper);
        }
        return removed;
    }
}
