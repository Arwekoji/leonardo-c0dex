package org.maven.util.design.writer;

import org.maven.config.Settings;

import static org.maven.util.design.writer.WriterConsole.*;
import static org.maven.util.design.writer.WriterFile.*;

/**
 * Единый фасад логирования: дублирует сообщения в консоль (с ANSI-тегами) и в файлы (очищенными от тегов).
 */
public final class Logger {

    private Logger() {}

    /**
     * Записывает обычное информационное сообщение в консоль и system.log
     */
    public static void log(Settings config, String message) {
        if (message == null) return;

        WriterConsole.printLog(message);
        if (config != null)
            saveLogLog(config, message);
    }

    /**
     * Записывает предупреждение в консоль и system.log
     */
    public static void warn(Settings config, String message) {
        if (message == null) return;

        printWarn(message);
        if (config != null) {
            saveLogWarn(config, message);
        }
    }

    /**
     * Записывает ошибку с полным стектрейсом в консоль и error.log
     */
    public static void error(Settings config, Throwable error, String description) {
        if (error == null && description == null) return;

        if (error != null)
            printError(error);
        else
            printWarn(description); // Если исключения нет, но есть описание ошибки

        if (config != null)
            saveLogError(config, error, description);
    }

    /**
     * Удобная перегрузка для ошибок, когда есть только само исключение без доп. текста
     */
    public static void error(Settings config, Throwable error) {
        error(config, error, null);
    }
}
