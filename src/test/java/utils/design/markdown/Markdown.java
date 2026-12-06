package utils.design.markdown;

import java.util.ArrayList;

/**
 * TODO: Добавить описание роли элемента.
 */
public class Markdown {
    private static final boolean DO_RENDER_TAGS = true;

    /**
     * Парсит текст по системе тегов и рендерит кастомную псевдографику согласно заданным правилам. Отключается флагом FLAG_ANSI_RENDER
     *
     * @param input Текст для форматирования с тегами
     * @return Отформатированный текст с ansi кодами вместо тегов
     */
    public static String renderTags(String input) {
        if (input == null || input.isBlank()) return "";
        if (!DO_RENDER_TAGS) return input;

        input = AnsiCodex.replaceColorTags(input);

        ArrayList<AnsiRule> openRules = new ArrayList<>();                    // Регистратор открытых тегов
        StringBuilder output = new StringBuilder(input.length() * 2); // Выделяем память с запасом, чтобы не тратить ресурс ЦП на операции расширения
        int i = 0;

        while (i < input.length()) {
            boolean isTag = false;
            for (AnsiRule rule : AnsiCodex.TAGS)                   // Сперва цикл ищет подходящие теги или сдвигает символ на шаг вперед по изначальной строке
                if (input.startsWith(rule.tag(), i)) {
                    boolean isOpen = false;                             // Если найден подходящий тег
                    isTag = true;

                    if (rule.isPair())
                        for (AnsiRule openRule : openRules)           // То идет проверка на "открытость" данного тега
                            if (rule.equals(openRule)) {                    // Если тег открыт, то он закрывается и вставляется Ansi завершения форматирования
                                isOpen = true;
                                break;
                            }
                    if (isOpen) {                                       // Если тег открыт, то он закрывается и вставляется Ansi завершения форматирования
                        openRules.remove(rule);
                        output.append(rule.getEnd());
                    } else {                                            // Иначе тег наоборот открывается и вставляется Ansi начала форматирования
                        if (rule.isPair())
                            openRules.add(rule);

                        output.append(rule.getStart());
                    }
                    i += rule.tag().length();                             // Незачем обрабатывать символы, лежащие внутри обработанного тега
                    break;
                }
            if (!isTag)
                output.append(input.charAt(i++));
        }

        return output.toString();
    }
}