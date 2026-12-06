package utils.design.markdown;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.maven.util.design.writer.TextTemplates.getLine;


/**
 * Набор полноценных тегов для использования в тексте
 */
public class AnsiCodex extends Markdown {
    public static final AnsiRule[] TAGS = {
            // Кастомные шаблоны
            new AnsiRule(
                    "---",
                    90 + AnsiRule.SGR_BASE_END + getLine() + AnsiRule.SGR_BASE_START + String.valueOf(AnsiRule.COLOR_FORETEXT_END),
                    AnsiRule.RESET, false
            ),  // Horisontal Rule
            // Discord-like Markdown теги
            new AnsiRule("***", "1;3"),                             // Жирный курсив
            new AnsiRule("**", 1),                                  // Жирный или увеличение яркости
            new AnsiRule("*",  3, 23),                      // Курсив
            new AnsiRule("__", 4, 24),                      // Подчеркивание
            new AnsiRule("||", 8, 28),                      // Спойлер
            new AnsiRule("~~", 9, 29),                      // Зачеркивание
            new AnsiRule("`", 90, AnsiRule.COLOR_BACKTEXT_END),     // Тёмный фон
            // Дополнительные возможности ANSI SGR (Скорей всего не отобразятся)
            new AnsiRule("<0>",   2, 22),                // Блёклый
            new AnsiRule("<$>",   5, 25),                // Мигание, медленное
            new AnsiRule("<$$>",  6, 25),                // Мигание, частое
            new AnsiRule("<->",   7, 27),                // Негатив (фон <-> текст)
            new AnsiRule("<[]>", 51, 54),                // Обрамлённый текст
            new AnsiRule("<()>", 52, 54),                // Окружённый текст
            new AnsiRule("<|>",  53, 55),                // Надчёркнутый текст
            new AnsiRule("<+>",  60, 65),                // Одинарное подчеркивание идеограммы
            new AnsiRule("<++>", 61, 65),                // Двойное подчеркивание идеограммы
            new AnsiRule("</>",  62, 65),                // Одинарное надчеркивание идеограммы
            new AnsiRule("<//>", 63, 65),                // Двойное надчеркивание идеограммы
            new AnsiRule("<'>",  64, 65),                // Обозначение ударения в идеограмме
            // Примитивные цвета текста и фона
            new AnsiRule("<d>", 30, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<dd>", 40, AnsiRule.COLOR_BACKTEXT_END),   // Black
            new AnsiRule("<r>", 31, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<rr>", 41, AnsiRule.COLOR_BACKTEXT_END),   // Red
            new AnsiRule("<g>", 32, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<gg>", 42, AnsiRule.COLOR_BACKTEXT_END),   // Green
            new AnsiRule("<y>", 33, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<yy>", 43, AnsiRule.COLOR_BACKTEXT_END),   // Yellow
            new AnsiRule("<b>", 34, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<bb>", 44, AnsiRule.COLOR_BACKTEXT_END),   // Blue
            new AnsiRule("<m>", 35, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<mm>", 45, AnsiRule.COLOR_BACKTEXT_END),   // Magenta
            new AnsiRule("<c>", 36, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<cc>", 46, AnsiRule.COLOR_BACKTEXT_END),   // Cyan
            new AnsiRule("<w>", 37, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<ww>", 47, AnsiRule.COLOR_BACKTEXT_END),   // White
            // Примитивные яркие цвета текста и фона
            new AnsiRule("<D>", 90, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<DD>", 100, AnsiRule.COLOR_BACKTEXT_END),   // Black
            new AnsiRule("<R>", 91, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<RR>", 101, AnsiRule.COLOR_BACKTEXT_END),   // Red
            new AnsiRule("<G>", 92, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<GG>", 102, AnsiRule.COLOR_BACKTEXT_END),   // Green
            new AnsiRule("<Y>", 93, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<YY>", 103, AnsiRule.COLOR_BACKTEXT_END),   // Yellow
            new AnsiRule("<B>", 94, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<BB>", 104, AnsiRule.COLOR_BACKTEXT_END),   // Blue
            new AnsiRule("<M>", 95, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<MM>", 105, AnsiRule.COLOR_BACKTEXT_END),   // Magenta
            new AnsiRule("<C>", 96, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<CC>", 106, AnsiRule.COLOR_BACKTEXT_END),   // Cyan
            new AnsiRule("<W>", 97, AnsiRule.COLOR_FORETEXT_END), new AnsiRule("<WW>", 107, AnsiRule.COLOR_BACKTEXT_END),   // White
            // Особые шрифты (Скорей всего не отобразятся)
            new AnsiRule("<f1>", 11, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f2>", 12, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f3>", 13, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f4>", 14, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f5>", 15, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f6>", 16, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f7>", 17, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f8>", 18, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f9>", 19, AnsiRule.SPECIAL_FONT_END),
            new AnsiRule("<f10>",20, AnsiRule.SPECIAL_FONT_END)
    };

    private static final Pattern RGB_PATTERN = Pattern.compile(
            "<([fb])RGB\\((\\d{1,3}),\\s*(\\d{1,3}),\\s*(\\d{1,3})\\)>(.*?)</\\1RGB\\(\\2,\\s*\\3,\\s*\\4\\)>",
            Pattern.DOTALL
    );

    public static String replaceColorTags(String text) {
        Matcher matcher = RGB_PATTERN.matcher(text);
        StringBuilder sb = new StringBuilder();

        while (matcher.find()) {
            boolean isFore = matcher.group(1).equals("f"); // "f" -> текст, "b" -> фон
            int r = Math.clamp(Integer.parseInt(matcher.group(2)), 0, 255);
            int g = Math.clamp(Integer.parseInt(matcher.group(3)), 0, 255);
            int b = Math.clamp(Integer.parseInt(matcher.group(4)), 0, 255);
            String content = matcher.group(5);

            // Формируем открывающий и закрывающий ANSI-теги через твой AnsiRule.getTag()
            String startTag = AnsiRule.getTag((isFore ? "38;2;" : "48;2;") + "%d;%d;%d".formatted(r, g, b));
            String endTag = AnsiRule.getTag(String.valueOf(isFore ? AnsiRule.COLOR_FORETEXT_END : AnsiRule.COLOR_BACKTEXT_END));

            String replacement = startTag + content + endTag;
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    public static String stripColorTags(String text) {
        if (text == null) return "";
        return RGB_PATTERN.matcher(text).replaceAll("$5");
    }

}

