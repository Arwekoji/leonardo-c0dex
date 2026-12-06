package org.maven.config;

import java.nio.file.Path;
import org.maven.config.section.*;

/**
 * Универсальная запись с настройками приложения
 */
public record Settings(
        Ui ui, Logic logic, Network network, Storage storage
) {
    public Settings {
        if(ui == null)       ui      = Ui.defaults();
        if(logic == null)    logic   = Logic.defaults();
        if(network == null)  network = Network.defaults();
        if(storage == null)  storage = Storage.defaults();
    }

    /**
     * Фабричный конструктор с дефолтными настройками
     *
     * @return Настройки по умолчанию
     */
    public static Settings defaults() {
        return new Settings(
                Ui.defaults(),
                Logic.defaults(),
                Network.defaults(),
                Storage.defaults()
        );
    }
}
