package util;

import java.time.LocalDateTime;

public class Logger
{
    public enum Level {
        INFO,
        WARNING,
        ERROR,
        OFF
    }
    public static void log(Level logLevel, String className, String methodName, String message) {
        String level = switch(logLevel) {
            case OFF -> ConsoleColors.WHITE_UNDERLINED + "[OFF]";
            case INFO -> ConsoleColors.CYAN_UNDERLINED + "[INFO]";
            case WARNING -> ConsoleColors.YELLOW_UNDERLINED + "[WARNING]";
            case ERROR -> ConsoleColors.RED_UNDERLINED + "[ERROR]";
        };
        level += ConsoleColors.RESET;

        LocalDateTime dateTime = LocalDateTime.now();

        System.out.println(level + " | " + dateTime + " | "  + className + ":" + methodName + " | " + message);
    }
}