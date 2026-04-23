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
          case OFF -> "OFF";
          case INFO -> "INFO";
          case WARNING -> "WARNING";
          case ERROR -> "ERROR";
        };

        LocalDateTime dateTime = LocalDateTime.now();

        System.out.println(dateTime + " | " + level + ": " + className + ":" + methodName + " | " + message);
    }
}
