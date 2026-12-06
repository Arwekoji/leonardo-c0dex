package org.maven.util.design.writer;

import org.maven.config.Settings;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

/**
 * Утилита атомарной записи и чтения файлов
 */
public final class WriterFile {

    private WriterFile() {
    }

    /**
     * Атомарно перезаписывает файл текстом (UTF-8) через временный .tmp файл
     */
    public static void writeText(Path filePath, String content) throws IOException {
        if (filePath == null || content == null)
            throw new IllegalArgumentException("Путь и содержимое файла не могут быть null");

        if (filePath.getParent() != null)
            Files.createDirectories(filePath.getParent());

        Path tempFile = filePath.resolveSibling(filePath.getFileName() + ".tmp");
        Files.writeString(tempFile, content, StandardCharsets.UTF_8);
        Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    /**
     * Сохраняет любой объект в JSON-файл с красивыми отступами
     */
    public static void saveJson(Path filePath, Object data, ObjectMapper mapper) throws IOException {
        if (data == null || mapper == null)
            throw new IllegalArgumentException("Данные и ObjectMapper обязательны");

        String json;
        if (data instanceof String str) {
            json = str;
        } else {
            tools.jackson.core.util.DefaultPrettyPrinter printer = new tools.jackson.core.util.DefaultPrettyPrinter();
            printer.indentArraysWith(tools.jackson.core.util.DefaultIndenter.SYSTEM_LINEFEED_INSTANCE);
            json = mapper.writer().with(printer).writeValueAsString(data);
        }

        writeText(filePath, json);
    }


    /**
     * Дописывает строку текста в конец файла (используется для логов)
     */
    public static void appendText(Path filePath, String line) throws IOException {
        if (filePath == null || line == null)
            throw new IllegalArgumentException("Путь и строка лога не могут быть null");

        if (filePath.getParent() != null)
            Files.createDirectories(filePath.getParent());

        Files.writeString(
                filePath,
                line + System.lineSeparator(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }

    // ================= LOG & ERROR PATTERNS ==============
    public static void saveLogLog(Settings config, String message) {
        if (config == null || message == null) return;
        writeAlert(config.storage().dirLogSystem(), TextTemplates.getAlertMessage("LOG", null, message));
    }

    public static void saveLogWarn(Settings config, String message) {
        if (config == null || message == null) return;
        writeAlert(config.storage().dirLogSystem(), TextTemplates.getAlertMessage("WRN", null, message));
    }

    public static void saveLogError(Settings config, Throwable error, String description) {
        if (config == null || (error == null && description == null)) return;

        String alert = TextTemplates.getAlertMessage("ERR", error, description);
        writeAlert(config.storage().dirLogError(), alert);

        if (error != null) {
            java.io.StringWriter sw = new java.io.StringWriter();
            error.printStackTrace(new java.io.PrintWriter(sw));
            try {
                appendText(config.storage().dirLogError(), "ErrorFullDescription:\n" + sw);
            } catch (IOException ignored) {
            }
        }
    }

    private static void writeAlert(Path logPath, String taggedAlert) {
        try {
            appendText(logPath, taggedAlert);
        } catch (IOException e) {
            WriterConsole.printError(e);
        }
    }
}
