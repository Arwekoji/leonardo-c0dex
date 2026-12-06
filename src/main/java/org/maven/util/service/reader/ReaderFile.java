package org.maven.util.service.reader;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Читает информацию из файлов
 */
public class ReaderFile {

    private ReaderFile() {}

    /**
     * Читает JSON-файл в указанный класс (возвращает null, если файла ещё нет)
     */
    public static <T> T loadJson(Path filePath, Class<T> type, ObjectMapper mapper) throws IOException {
        if (filePath == null || Files.notExists(filePath) || Files.size(filePath) == 0L)
            return null;

        return mapper.readValue(filePath.toFile(), type);
    }

    /**
     * Читает JSON-файл в сложный тип (например, List<String> или Set<String>)
     */
    public static <T> T loadJson(Path filePath, TypeReference<T> typeRef, ObjectMapper mapper) throws IOException {
        if (filePath == null || Files.notExists(filePath) || Files.size(filePath) == 0L)
            return null;

        return mapper.readValue(filePath.toFile(), typeRef);
    }
}
