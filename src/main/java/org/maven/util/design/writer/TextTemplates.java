package org.maven.util.design.writer;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;

/** Set of text templates for different sources */
public class TextTemplates {
    public static final String DEFAULT_LINE_SEGMENT = "─";
    public static final int DEFAULT_LINE_LENGTH = 55;

    public static String getLine(String lineSegment, int lineLength) {
        return lineSegment.repeat(lineLength);
    }

    public static String getLine(int lineLength) {
        return DEFAULT_LINE_SEGMENT.repeat(lineLength);
    }

    public static String getLine(String lineSegment) {
        return lineSegment.repeat(DEFAULT_LINE_LENGTH);
    }

    public static String getLine() {
        return DEFAULT_LINE_SEGMENT.repeat(DEFAULT_LINE_LENGTH);
    }

    public static String getAlertMessage(String type, Throwable error, String alertDesc) {
        LocalDateTime clock = LocalDateTime.now();
        int ms = clock.get(ChronoField.MILLI_OF_SECOND);

        // Normalize first argument - type of alert. SB because it is faster than formatter
        StringBuilder alertTextBlock = new StringBuilder();

        // DateTime Stamp
        alertTextBlock
                .append("[")
                .append((type == null || type.isBlank()) ? "MSG" : type)
                .append("] ")
                .append(clock.toLocalDate().toString())
                .append("/")
                .append(clock.toLocalTime().truncatedTo(ChronoUnit.SECONDS))
                .append(".")
                .append(ms / 100)
                .append((ms / 10) % 10)
                .append(ms % 10)
                .append(" : (");

        // Normalize second and third arguments - error name and custom description if exist
        String errorName = (error == null) ? "n/e" : error.getClass().getSimpleName();
        alertTextBlock
                .append(errorName.equals("") ? "error" : errorName)
                .append(")")
                .append((alertDesc == null || alertDesc.isBlank()) ? "" : (" : " + alertDesc));

        // Set additional description for error
        if (error != null) {
            StringWriter sw = new StringWriter();
            error.printStackTrace(new PrintWriter(sw)); // Get full description of error
            alertTextBlock
                    .append(System.lineSeparator())
                    .append("---error_full_description---")
                    .append(System.lineSeparator())
                    .append("+++")
                    .append(System.lineSeparator())
                    .append(sw)
                    .append("+++");
        }

        return alertTextBlock.toString();
    }
}
