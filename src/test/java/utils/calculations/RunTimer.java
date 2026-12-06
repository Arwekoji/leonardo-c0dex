package utils.calculations;

import java.time.Duration;
import java.time.LocalTime;

import static org.maven.util.design.writer.WriterConsole.printLog;

/** Time measurement of method efficiency */
public class RunTimer {
    private static LocalTime lastTimeSample = LocalTime.now();

    // ================ RUN TIMER ================

    /** Set start point of timer */
    public static void setTimer() {
        lastTimeSample = LocalTime.now();
    }

    /** Declare timer result and set new start point */
    public static void setTimerAndDeclare() {
        lastTimeSample = LocalTime.now();
        declareTimer();
    }

    /** Declare timer result */
    public static void declareTimer() {
        LocalTime currentTime = LocalTime.now();
        printLog("Timer: <g>%s<g> between [<m>%s<m>] and [<m>%s<m>]".formatted(
                Duration.between(lastTimeSample, currentTime).toMillis(),
                lastTimeSample, currentTime
        ));
    }
}