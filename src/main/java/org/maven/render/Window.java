package org.maven.render;

import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.WinDef;
import io.avaje.webview.Webview;
import org.maven.config.Settings;
import org.maven.config.section.Storage;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Windows окно с интерфейсом сервера
 */
public class Window {
    public static Webview shell;
    private final TrayManager trayManager = new TrayManager();


    public void open(Settings settings) {
        String title = settings.ui().window().title();

        shell = Webview.builder()
                .title(title)
                .width(settings.ui().window().width())
                .height(settings.ui().window().height())
                .enableDeveloperTools(settings.ui().window().enableDevMode())
                .build();

        try {
            Path iconPath = Storage.FRONTEND_FILE_APP_ICON.toAbsolutePath();
            if (Files.exists(iconPath)) {
                shell.setIcon(iconPath);
            }

            shell.onCloseRequested(() -> {
                if (trayManager.isAllowClose()) {
                    return true;
                }
                shell.hideWindow();
                return false;
            });

            shell.bind("nativeLoadSettings", (args) -> {
                try {
                    Path path = settings.storage().dirClientSettings();
                    return Files.exists(path) ? Files.readString(path) : "{}";
                } catch (Exception e) {
                    return "{}";
                }
            });

            shell.bind("nativeSaveSettings", (args) -> {
                try {
                    if (args == null || args.isEmpty()) return "false";
                    String cleanJson = args.trim();
                    if (cleanJson.startsWith("[") && cleanJson.endsWith("]")) {
                        cleanJson = new tools.jackson.databind.ObjectMapper().readValue(cleanJson, String.class);
                    }
                    Path path = settings.storage().dirClientSettings();
                    if (path.getParent() != null) Files.createDirectories(path.getParent());
                    Files.writeString(path, cleanJson);
                    return "true";
                } catch (Exception e) {
                    return "false";
                }
            });

            shell.dispatch(() -> {
                long rawPtr = shell.nativeWindowPointer().address();
                WinDef.HWND hwnd = new WinDef.HWND(Pointer.createConstant(rawPtr));
                trayManager.attach(hwnd, title, Storage.FRONTEND_FILE_APP_ICON.toString());
            });

            String url = "http://localhost:" + settings.network().serverPort() + Storage.FRONTEND_DESKTOP_ENTRY_ROUTE;
            shell.navigate(url);
            shell.run();
        } finally {
            trayManager.dispose();
            if (shell != null) {
                try {
                    shell.close();
                } catch (Exception ignored) {
                }
                shell = null;
            }
        }
    }
}
