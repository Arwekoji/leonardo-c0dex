package utils.design;

import utils.design.markdown.Markdown;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;

/**
 * TODO: Добавить описание роли элемента.
 */
public class TextTemplatesAdvanced {
    private final static String DEFAULT_COLOR = "w";
    private final static String DEFAULT_ERROR_TAG = "<r>";

    /** Returns colored console alert with already processed tags */
    public static String getAlertMessageMD(String colorTag, String type, Throwable error, String alertDesc) {
        LocalDateTime clock = LocalDateTime.now();
        int ms = clock.get(ChronoField.MILLI_OF_SECOND);

        // SB because it is faster than formatter
        StringBuilder alertTextBlock = new StringBuilder();
        StringBuilder textConstructor = new StringBuilder();
        if (colorTag == null || colorTag.isBlank())
            colorTag = DEFAULT_COLOR;

        // Colored header
        textConstructor
                .append("[<")
                .append(colorTag)
                .append(">")
                .append((type == null || type.isBlank()) ? "MSG" : type)
                .append("<")
                .append(colorTag)
                .append(">] ");

        alertTextBlock.append(Markdown.renderTags(textConstructor.toString()));
        textConstructor.setLength(0);

        // DateTime Stamp and error header without ansi codes
        alertTextBlock
                .append(clock.toLocalDate().toString())
                .append("/")
                .append(clock.toLocalTime().truncatedTo(ChronoUnit.SECONDS))
                .append(".")
                .append(ms / 100)
                .append((ms / 10) % 10)
                .append(ms % 10)
                .append(" : (")
                .append(error == null ? "n/e" : error.getClass().getSimpleName().isEmpty() ? "error" : error.getClass().getSimpleName())
                .append(")");

        // alert custom description with ansi codes
        textConstructor.append((alertDesc == null || alertDesc.isBlank()) ? "" : (" : *" + alertDesc + "*"));
        alertTextBlock.append(Markdown.renderTags(textConstructor.toString()));

        // Set additional description for error
        if (error != null) {
            StringWriter sw = new StringWriter();
            error.printStackTrace(new PrintWriter(sw)); // Get full description of error
            alertTextBlock
                    .append(System.lineSeparator())
                    .append(Markdown.renderTags(DEFAULT_ERROR_TAG))
                    .append("---error_full_description---")
                    .append(System.lineSeparator())
                    .append("+++")
                    .append(System.lineSeparator())
                    .append(sw)
                    .append("+++")
                    .append(Markdown.renderTags(DEFAULT_ERROR_TAG));
        }

        return alertTextBlock.toString();
    }


    /**
     * Выводит в консоль блок текста с разделителем и заголовком задачи
     *
     * @param taskNumber    Номер задачи
     * @param taskClassName Название класса в задаче
     */
    public static String getTaskSeparator(int taskNumber, String taskClassName) {
        return String.format("""
                
                ---
                **<g>Task #%d<g>** (Class *%s*):
                
                """, taskNumber, taskClassName);
    }

    /**
     * Парсит заданную строку по настраиваемым тегам, формируя строку таблицы с заданными параметрами ширины столбцов
     *
     * @param input        Строка для парсинга
     * @param separatorTag Набор символов, которые парсер воспринимает как тег
     * @param separatorCol Комбинация символов, которая заменяет тег-сепаратор
     * @param colsSize     Массив с набором размеров для каждого столбца. Не может быть меньше 1, но может быть меньше числа столбцов
     * @return Отформатированная по правилам таблицы строка
     */
    public static String getCols(String input, String separatorTag, String separatorCol, int[] colsSize) {
        if (input == null || input.isEmpty() || colsSize.length < 1)
            return input;

        String[] cols = input.split(separatorTag);

        StringBuilder output = new StringBuilder(input.length() * 2);

        for (int i = 0; i < cols.length; i++) {
            int colSize = colsSize[Math.min(colsSize.length - 1, i)];
            output.append(
                    String.format("%-" + colSize + "s" + separatorCol, cols[i])
            );
        }

        return output.toString();
    }

    /**
     * Парсит заданную строку по настраиваемым тегам, формируя строку таблицы с заданным параметром ширины столбцов
     *
     * @param input        Строка для парсинга
     * @param separatorTag Набор символов, которые парсер воспринимает как тег
     * @param separatorCol Комбинация символов, которая заменяет тег-сепаратор
     * @param colsSize     Фиксированный размер ширины каждого столбца
     * @return Отформатированная по правилам таблицы строка
     */
    public static String getCols(String input, String separatorTag, String separatorCol, int colsSize) {
        return getCols(input, separatorTag, separatorCol, new int[]{colsSize});
    }
}
