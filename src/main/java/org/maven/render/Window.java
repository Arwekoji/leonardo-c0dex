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

    private interface User32Ex extends StdCallLibrary {
        User32Ex INSTANCE = Native.load("user32", User32Ex.class, W32APIOptions.DEFAULT_OPTIONS);
        boolean SystemParametersInfoW(int uiAction, int uiParam, WinDef.RECT pvParam, int fWinIni);
        int GetDpiForWindow(WinDef.HWND hwnd);
        boolean SetWindowPos(WinDef.HWND hWnd, WinDef.HWND hWndInsertAfter, int X, int Y, int cx, int cy, int uFlags);
    }

    private void applyWorkAreaBounds(WinDef.HWND hwnd, WinDef.RECT workArea, boolean fs, int customW, int customH) {
        if (hwnd == null) return;
        int dpi = User32Ex.INSTANCE.GetDpiForWindow(hwnd);
        double scale = dpi > 0 ? (dpi / 96.0) : 1.0;

        int physMaxW = workArea.right - workArea.left;
        int physMaxH = workArea.bottom - workArea.top;
        int targetW = fs ? physMaxW : Math.min((int) Math.round(customW * scale), physMaxW);
        int targetH = fs ? physMaxH : Math.min((int) Math.round(customH * scale), physMaxH);
        int targetX = fs ? workArea.left : workArea.left + Math.max(0, (physMaxW - targetW) / 2);
        int targetY = fs ? workArea.top : workArea.top + Math.max(0, (physMaxH - targetH) / 2);

        User32Ex.INSTANCE.SetWindowPos(hwnd, null, targetX, targetY, targetW, targetH, 0x0004 | 0x0040);
    }

    public void open(ConfigManager configManager) {
        Settings settings = configManager.getSettings();
        String title = settings.ui().window().title();

        WinDef.RECT workArea = new WinDef.RECT();
        User32Ex.INSTANCE.SystemParametersInfoW(0x0030, 0, workArea, 0);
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

        final WinDef.HWND[] hwndRef = new WinDef.HWND[1];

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
                Ui.WindowConfig nextWin = new Ui.WindowConfig(cur.ui().window().title(), cur.ui().window().width(), cur.ui().window().height(), nextFs, cur.ui().window().enableDevMode());
                configManager.setSettings(new Settings(new Ui(nextWin, cur.ui().defaultTheme(), cur.ui().maxChatDomMessages(), cur.ui().fontScalePercent()), cur.logic(), cur.network(), cur.storage()));
                configManager.saveSettingsFile();
                shell.dispatch(() -> applyWorkAreaBounds(hwndRef[0], workArea, nextFs, nextWin.width(), nextWin.height()));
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
                hwndRef[0] = new WinDef.HWND(Pointer.createConstant(rawPtr));
                trayManager.attach(hwndRef[0], title, Storage.FRONTEND_FILE_APP_ICON.toString());
                applyWorkAreaBounds(hwndRef[0], workArea, fs, initW, initH);
            });

            shell.navigate("http://localhost:" + settings.network().serverPort() + Storage.FRONTEND_DESKTOP_ENTRY_ROUTE);
            shell.run();
        } finally {
            trayManager.dispose();
            if (shell != null) { try { shell.close(); } catch (Exception ignored) {} shell = null; }
        }
    }
}
