package org.maven.render;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.WString;
import com.sun.jna.platform.win32.BaseTSD;
import com.sun.jna.platform.win32.Guid;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinUser;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Системный трей Windows (Shell_NotifyIconW) на системном классе окна STATIC
 */
public final class TrayManager {
    private static final int WM_USER = 0x0400;
    private static final int WM_TRAYICON = WM_USER + 42;
    private static final int WM_LBUTTONDBLCLK = 0x0203;
    private static final int WM_RBUTTONUP = 0x0205;
    private static final int GWLP_WNDPROC = -4;

    private static final int NIM_ADD = 0x00000000;
    private static final int NIM_DELETE = 0x00000002;
    private static final int NIF_MESSAGE = 0x00000001;
    private static final int NIF_ICON = 0x00000002;
    private static final int NIF_TIP = 0x00000004;

    private static final int TPM_RETURNCMD = 0x0100;
    private static final int TPM_RIGHTBUTTON = 0x0002;
    private static final int TPM_BOTTOMALIGN = 0x0020;
    private static final int MF_STRING = 0x00000000;
    private static final int MF_SEPARATOR = 0x00000800;

    private static final int ID_TRAY_OPEN = 1001;
    private static final int ID_TRAY_EXIT = 1002;

    private WinDef.HWND appHwnd;

    private interface StdCallWindowProc extends StdCallLibrary.StdCallCallback {
        WinDef.LRESULT callback(WinDef.HWND hwnd, int uMsg, WinDef.WPARAM wParam, WinDef.LPARAM lParam);
    }

    @Structure.FieldOrder({"cbSize", "hWnd", "uID", "uFlags", "uCallbackMessage", "hIcon", "szTip",
            "dwState", "dwStateMask", "szInfo", "uTimeoutOrVersion", "szInfoTitle", "dwInfoFlags", "guidItem", "hBalloonIcon"})
    public static class NOTIFYICONDATAW extends Structure {
        public int cbSize;
        public WinDef.HWND hWnd;
        public int uID;
        public int uFlags;
        public int uCallbackMessage;
        public WinDef.HICON hIcon;
        public char[] szTip = new char[128];
        public int dwState;
        public int dwStateMask;
        public char[] szInfo = new char[256];
        public int uTimeoutOrVersion;
        public char[] szInfoTitle = new char[64];
        public int dwInfoFlags;
        public Guid.GUID guidItem = new Guid.GUID();
        public WinDef.HICON hBalloonIcon;

        public NOTIFYICONDATAW() {
            this.cbSize = size();
        }
    }

    private interface Shell32Ex extends StdCallLibrary {
        Shell32Ex INSTANCE = Native.load("shell32", Shell32Ex.class, W32APIOptions.DEFAULT_OPTIONS);
        boolean Shell_NotifyIconW(int dwMessage, NOTIFYICONDATAW lpData);
    }

    private interface User32Ex extends StdCallLibrary {
        User32Ex INSTANCE = Native.load("user32", User32Ex.class, W32APIOptions.DEFAULT_OPTIONS);

        WinDef.HWND CreateWindowExW(int dwExStyle, WString lpClassName, WString lpWindowName, int dwStyle,
                                    int x, int y, int nWidth, int nHeight, WinDef.HWND hWndParent,
                                    WinDef.HMENU hMenu, WinDef.HINSTANCE hInstance, Pointer lpParam);
        BaseTSD.LONG_PTR SetWindowLongPtrW(WinDef.HWND hWnd, int nIndex, StdCallWindowProc newProc);
        BaseTSD.LONG_PTR SetWindowLongPtrW(WinDef.HWND hWnd, int nIndex, BaseTSD.LONG_PTR newProc);
        WinDef.LRESULT CallWindowProcW(BaseTSD.LONG_PTR lpPrevWndFunc, WinDef.HWND hWnd, int Msg, WinDef.WPARAM wParam, WinDef.LPARAM lParam);
        WinDef.HMENU CreatePopupMenu();
        boolean AppendMenuW(WinDef.HMENU hMenu, int uFlags, int uIDNewItem, WString lpNewItem);
        int TrackPopupMenu(WinDef.HMENU hMenu, int uFlags, int x, int y, int nReserved, WinDef.HWND hWnd, Pointer prcRect);
        boolean DestroyMenu(WinDef.HMENU hMenu);
    }

    private WinDef.HWND msgHwnd;
    private WinDef.HICON trayHicon;
    private BaseTSD.LONG_PTR origProc;
    private StdCallWindowProc msgProc;
    private volatile boolean allowClose = false;
    private volatile boolean iconAdded = false;

    public boolean isAllowClose() {
        return allowClose;
    }

    public void attach(WinDef.HWND appHwnd, String appTitle, String iconRelativePath) {
        try {
            this.appHwnd = appHwnd;
            WinDef.HMODULE hInst = Kernel32.INSTANCE.GetModuleHandle(null);
            msgHwnd = User32Ex.INSTANCE.CreateWindowExW(
                    0, new WString("STATIC"), new WString("TrayHelper"), 0,
                    0, 0, 0, 0, null, null, hInst, null
            );
            if (msgHwnd == null) return;

            msgProc = (h, uMsg, wParam, lParam) -> {
                if (uMsg == WM_TRAYICON) {
                    int ev = lParam.intValue() & 0xFFFF;
                    if (ev == WM_LBUTTONDBLCLK) {
                        restoreWindow();
                    } else if (ev == WM_RBUTTONUP) {
                        showContextMenu(h);
                    }
                    return new WinDef.LRESULT(0);
                }
                return User32Ex.INSTANCE.CallWindowProcW(origProc, h, uMsg, wParam, lParam);
            };
            origProc = User32Ex.INSTANCE.SetWindowLongPtrW(msgHwnd, GWLP_WNDPROC, msgProc);

            Path iconPath = Path.of(iconRelativePath).toAbsolutePath();
            if (Files.exists(iconPath)) {
                trayHicon = new WinDef.HICON(
                        User32.INSTANCE.LoadImage(null, iconPath.toString(), WinUser.IMAGE_ICON, 16, 16, WinUser.LR_LOADFROMFILE)
                );
            }

            NOTIFYICONDATAW nid = new NOTIFYICONDATAW();
            nid.hWnd = msgHwnd;
            nid.uID = 1;
            nid.uFlags = NIF_MESSAGE | NIF_TIP | (trayHicon != null ? NIF_ICON : 0);
            nid.uCallbackMessage = WM_TRAYICON;
            nid.hIcon = trayHicon;

            String tip = appTitle + " (Сервер активен)";
            char[] tipChars = tip.toCharArray();
            System.arraycopy(tipChars, 0, nid.szTip, 0, Math.min(tipChars.length, 127));

            iconAdded = Shell32Ex.INSTANCE.Shell_NotifyIconW(NIM_ADD, nid);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showContextMenu(WinDef.HWND helperHwnd) {
        WinDef.HMENU hMenu = User32Ex.INSTANCE.CreatePopupMenu();
        if (hMenu == null) return;

        try {
            User32Ex.INSTANCE.AppendMenuW(hMenu, MF_STRING, ID_TRAY_OPEN, new WString("Открыть окно"));
            User32Ex.INSTANCE.AppendMenuW(hMenu, MF_SEPARATOR, 0, null);
            User32Ex.INSTANCE.AppendMenuW(hMenu, MF_STRING, ID_TRAY_EXIT, new WString("Выход"));

            WinDef.POINT pt = new WinDef.POINT();
            User32.INSTANCE.GetCursorPos(pt);
            User32.INSTANCE.SetForegroundWindow(helperHwnd);

            int cmd = User32Ex.INSTANCE.TrackPopupMenu(
                    hMenu, TPM_RETURNCMD | TPM_RIGHTBUTTON | TPM_BOTTOMALIGN,
                    pt.x, pt.y, 0, helperHwnd, null
            );

            if (cmd == ID_TRAY_OPEN) {
                restoreWindow();
            } else if (cmd == ID_TRAY_EXIT) {
                requestFullExit();
            }
        } finally {
            User32Ex.INSTANCE.DestroyMenu(hMenu);
        }
    }

    public void restoreWindow() {
        if (Window.shell != null) {
            Window.shell.dispatch(() -> {
                if (Window.shell != null) {
                    Window.shell.showWindow();
                    Window.shell.focusWindow();
                }
            });
        }
    }

    public void requestFullExit() {
        allowClose = true;
        dispose();
        if (appHwnd != null) {
            User32.INSTANCE.PostMessage(appHwnd, 0x0010, new WinDef.WPARAM(0), new WinDef.LPARAM(0));
        }
    }

    public void dispose() {
        if (iconAdded && msgHwnd != null) {
            NOTIFYICONDATAW nid = new NOTIFYICONDATAW();
            nid.hWnd = msgHwnd;
            nid.uID = 1;
            Shell32Ex.INSTANCE.Shell_NotifyIconW(NIM_DELETE, nid);
            iconAdded = false;
        }
        if (msgHwnd != null) {
            if (origProc != null) {
                User32Ex.INSTANCE.SetWindowLongPtrW(msgHwnd, GWLP_WNDPROC, origProc);
                origProc = null;
            }
            User32.INSTANCE.DestroyWindow(msgHwnd);
            msgHwnd = null;
        }
        if (trayHicon != null) {
            User32.INSTANCE.DestroyIcon(trayHicon);
            trayHicon = null;
        }
    }
}
