package utils.design.markdown;

import org.jspecify.annotations.NonNull;

/**
 * Набор ANSI кодировок для формирования тега псевдографики
 *
 * @param tag Ansi-код, который определяет тип форматирования
 * @param ansiStart Типовой открывающий Ansi-код
 * @param ansiEnd   Типовой закрывающий Ansi-код
 * @param isPair    Требует ли тег пару для форматирования текста между. Если нет, это текстовый шаблон
 */
public record AnsiRule(String tag, String ansiStart, String ansiEnd, boolean isPair) {
    public static final String SGR_BASE_START = "\u001B[";
    public static final String SGR_BASE_END = "m";
    public static final String RESET = "0";
    public static final int COLOR_FORETEXT_END = 39;
    public static final int COLOR_BACKTEXT_END = 49;
    public static final int SPECIAL_FONT_END = 10;

    /**
     * Конструктор правила/тега
     *
     * @param tagStart  Как выглядит тег до форматирования
     * @param ansiStart ANSI код тега, который открывает форматирование
     * @param ansiEnd   ANSI код тега, который закрывает форматирование
     */
    public AnsiRule(String tagStart, int ansiStart, int ansiEnd) {
        this(tagStart, String.valueOf(ansiStart), String.valueOf(ansiEnd), true);
    }

    public AnsiRule(String tagStart, int ansiStart) {
        this(tagStart, String.valueOf(ansiStart), RESET, true);
    }

    public AnsiRule(String tagStart, String ansiStart) {
        this(tagStart, ansiStart, RESET, true);
    }

    @Override
    public String toString() {
        return getTag(ansiStart);
    }

    public String getStart() {
        return toString();
    }

    public String getEnd() {
        return getTag(ansiEnd);
    }

    public static String getTag(String tag) {
        return SGR_BASE_START + tag + SGR_BASE_END;
    }
}