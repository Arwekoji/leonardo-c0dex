package org.maven.util.design.writer;


/**
 * TODO: Добавить описание роли элемента.
 */
public class WriterConsole {

    // ================= PRINT (NO) MARKDOWN ===============
    public static void print(String text) {
        System.out.print(text);
    }

    public static void println(String text) {
        System.out.println(text);
    }

    // ============== LINE PATTERN ==============
    public static void printLine(String lineSegment, int lineLength) {
        println(TextTemplates.getLine(lineSegment, lineLength));
    }

    public static void printLine(int lineLength) {
        println(TextTemplates.getLine(lineLength));
    }

    public static void printLine(String lineSegment) {
        println(TextTemplates.getLine(lineSegment));
    }

    public static void printLine() {
        println(TextTemplates.getLine());
    }

    public static void printEmptyLine() {
        System.out.println();
    }

    public static void printEmptyLine(int quantity) {
        for (int i = 0; i < quantity; i++)
            printEmptyLine();
    }

    // ================= ERROR PATTERNS ==============
    public static void printLog(String message) {
        println(TextTemplates.getAlertMessage("LOG", null, message));
    }

    public static void printWarn(String message) {
        println(TextTemplates.getAlertMessage("WRN", null, message));
    }

    public static void printError(Throwable error) {
        println(TextTemplates.getAlertMessage("ERR", error, null));
    }

    public static <T extends Throwable> T printAndGetError(T error) {
        printError(error);
        return error;
    }

    public static <T extends Throwable> void printAndThrowError(T error) throws T {
        printError(error);
        throw error;
    }
}