package org.maven.render;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;
import io.avaje.webview.Webview;
import org.maven.config.ConfigManager;
import org.maven.config.Settings;
import org.maven.config.section.Storage;
import org.maven.config.section.Ui;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;

public class Window {
    public static Webview shell;
    private final TrayManager trayManager = new TrayManager();

    private interface User32Spi extends StdCallLibrary {
        User32Spi INSTANCE = Native.load("user32", User32Spi.class, W32APIOptions.DEFAULT_OPTIONS);
        boolean SystemParametersInfoW(int uiAction, int uiParam, WinDef.RECT pvParam, int fWinIni);
    }

    public void open(ConfigManager configManager) {
        Settings settings = configManager.getSettings();
        String title = settings.ui().window().title();

        WinDef.RECT workArea = new WinDef.RECT();
        User32Spi.INSTANCE.SystemParametersInfoW(0x0030, 0, workArea, 0);
        int maxW = Math.max(800, workArea.right - workArea.left);
        int maxH = Math.max(600, workArea.bottom - workArea.top);

        boolean fs = settings.ui().window().enableFullscreen();
        int initW = fs ? maxW : Math.max(800, Math.min(settings.ui().window().width(), maxW));
        int initH = fs ? maxH : Math.max(600, Math.min(settings.ui().window().height(), maxH));

        shell = Webview.builder()
                .title(title)
                .width(initW)
                .height(initH)
                .enableDeveloperTools(settings.ui().window().enableDevMode())
                .build();

        try {
            Path iconPath = Storage.FRONTEND_FILE_APP_ICON.toAbsolutePath();
            if (Files.exists(iconPath)) shell.setIcon(iconPath);

            shell.onCloseRequested(() -> {
                if (trayManager.isAllowClose()) return true;
                shell.hideWindow();
                return false;
            });

            shell.bind("nativeExitApp", (args) -> { trayManager.requestFullExit(); return "true"; });

            shell.bind("nativeSetFullscreen", (args) -> {
                boolean nextFs = args != null && args.contains("true");
                Settings cur = configManager.getSettings();
                int targetW = nextFs ? maxW : Math.max(800, Math.min(cur.ui().window().width(), maxW));
                int targetH = nextFs ? maxH : Math.max(600, Math.min(cur.ui().window().height(), maxH));
                Ui.WindowConfig nextWin = new Ui.WindowConfig(cur.ui().window().title(), cur.ui().window().width(), cur.ui().window().height(), nextFs, cur.ui().window().enableDevMode());
                configManager.setSettings(new Settings(new Ui(nextWin, cur.ui().defaultTheme(), cur.ui().maxChatDomMessages(), cur.ui().fontScalePercent()), cur.logic(), cur.network(), cur.storage()));
                configManager.saveSettingsFile();
                shell.dispatch(() -> shell.setSize(targetW, targetH));
                return "true";
            });

            shell.bind("nativeSaveWindowBounds", (args) -> {
                try {
                    Settings cur = configManager.getSettings();
                    if (cur.ui().window().enableFullscreen()) return "ignored";
                    ObjectMapper mapper = new ObjectMapper();
                    String clean = args.trim().startsWith("[") ? mapper.readValue(args.trim(), String.class) : args.trim();
                    JsonNode node = mapper.readTree(clean);
                    int rawW = node.path("width").asInt(initW);
                    int rawH = node.path("height").asInt(initH);
                    int w = Math.max(800, Math.min(rawW, maxW));
                    int h = Math.max(600, Math.min(rawH, maxH));

                    Ui.WindowConfig nextWin = new Ui.WindowConfig(cur.ui().window().title(), w, h, false, cur.ui().window().enableDevMode());
                    configManager.setSettings(new Settings(new Ui(nextWin, cur.ui().defaultTheme(), cur.ui().maxChatDomMessages(), cur.ui().fontScalePercent()), cur.logic(), cur.network(), cur.storage()));
                    configManager.saveSettingsFile();
                    if (w != rawW || h != rawH) shell.dispatch(() -> shell.setSize(w, h));
                    return "true";
                } catch (Exception e) { return "false"; }
            });

            shell.bind("nativeLoadSettings", (args) -> {
                try {
                    Path path = settings.storage().dirClientSettings();
                    return Files.exists(path) ? Files.readString(path) : "{}";
                } catch (Exception e) { return "{}"; }
            });

            shell.bind("nativeSaveSettings", (args) -> {
                try {
                    if (args == null || args.isEmpty()) return "false";
                    String cleanJson = args.trim().startsWith("[") ? new ObjectMapper().readValue(args.trim(), String.class) : args.trim();
                    Path path = settings.storage().dirClientSettings();
                    if (path.getParent() != null) Files.createDirectories(path.getParent());
                    Files.writeString(path, cleanJson);
                    return "true";
                } catch (Exception e) { return "false"; }
            });

            shell.dispatch(() -> {
                long rawPtr = shell.nativeWindowPointer().address();
                WinDef.HWND hwnd = new WinDef.HWND(Pointer.createConstant(rawPtr));
                trayManager.attach(hwnd, title, Storage.FRONTEND_FILE_APP_ICON.toString());
            });

            shell.navigate("http://localhost:" + settings.network().serverPort() + Storage.FRONTEND_DESKTOP_ENTRY_ROUTE);
            shell.run();
        } finally {
            trayManager.dispose();
            if (shell != null) { try { shell.close(); } catch (Exception ignored) {} shell = null; }
        }
    }
}
