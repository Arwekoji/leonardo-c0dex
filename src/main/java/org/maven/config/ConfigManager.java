package org.maven.config;

import org.maven.util.design.writer.Logger;
import org.maven.util.design.writer.WriterConsole;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Управление настройками системы
 */
public class ConfigManager {
    private final ObjectMapper mapper;
    private Settings settings;
    private final Path configPath; // Есть соблазн брать напрямую из Initializer, но еще должны быть тесты

    /**
     * Конструктор, загружает настройки из файла или подгружает их на диск при отсутствии и берет дефолтные
     * @param configPath
     * @param mapper
     */
    public ConfigManager(Path configPath, ObjectMapper mapper) {
        // TODO: На будущее: Добавить проверку для слишком малых экранов, чтобы прога не запускалась на чем то меньшем, чем 800х600 или смартфонах
        this.mapper = mapper;
        this.configPath = configPath;
        loadSettingsFile();
    }

    /**
     * Геттер для взятия записи настроек
     * @return Запись настроек
     */
    public Settings getSettings() {
        return settings;
    }

    /**
     * Создание актуальных настроек системы. Иммутабельные, старые соберет сборщик мусора. Можно делать в любой момент жизненного цикла
     * @param settings Новые настройки извне
     */
    public void setSettings(Settings settings) {
        this.settings = settings;
    }

    // Создается новый settings. Лучше только при запуске игры

    /**
     * Загружает настройки из файла или подгружает их на диск при отсутствии и берет дефолтные
     */
    public void loadSettingsFile() {
        try {
            if(configPath == null || Files.notExists(configPath)) {
                setSettings(Settings.defaults());
                saveSettingsFile();
            } else
                setSettings(mapper.readValue(configPath.toFile(), Settings.class));
        } catch (Exception error) {
            WriterConsole.printError(error);
            setSettings(Settings.defaults());
        }
    }

    /**
     * Сохранение актуальных настроек в дефолтную папку
     */
    public void saveSettingsFile() {
        // Содержимое settings отправляется в файл. Лучше пореже
        try {
            if(configPath == null)
                return;

            if(configPath.getParent() != null)
                Files.createDirectories(configPath.getParent()); // Создаем папку в нужном месте, если нет файла, но есть путь

            mapper.writerWithDefaultPrettyPrinter().writeValue(configPath.toFile(), getSettings());
        } catch (Exception error) {
            WriterConsole.printError(error);
        }
    }
}