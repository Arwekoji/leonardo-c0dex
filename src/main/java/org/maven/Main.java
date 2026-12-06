package org.maven;

import org.maven.util.design.writer.TextTemplates;
import org.maven.util.design.writer.WriterFile;

import java.io.IOException;
import java.nio.file.Path;

import static org.maven.util.design.writer.WriterConsole.printError;

/**
 * Entry point
 */
public class Main {
    /**
     * Starts server and server's UI with try-catch universal defense
     * @param args Arguments of entry point
     */
    public static void main(String[] args) {
        try {
            new Initializer().start(args);
        } catch (Throwable error) {
            printError(error);
            try { // try to save log file
                WriterFile.appendText(Path.of("crash_report.log"), TextTemplates.getAlertMessage("ERR", error, "MAIN ERROR"));
            } catch (IOException e) {
                printError(e);
            }
            System.exit(1); // Close process with error #1 (Zombie defense)
        }
    }
}

/*

[ 1. UI / Клиент (data/client) ]  ──(WebSocket / HTTP JSON)──┐
                                                             ▼
[ 2. Сеть и Оболочка (network + render) ]  ──(передаёт Packet)──► [ 3. Игровой движок (engine) ]
                                                                     │          ▲
                                                       (даёт задачи) │          │ (возвращает JSON/текст)
                                                                     ▼          │
                                                               [ 4. Мозги ИИ (agents) ]
                                                                     │
                                            ┌────────────────────────┴────────────────────────┐
                                            ▼                                                 ▼
                           [ 5. Ядро данных (state + config + util) ] ◄─────────────── (читает/пишет мир)


 */