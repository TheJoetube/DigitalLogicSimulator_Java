package util;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger
{
    public enum Level {
        INFO,
        WARNING,
        ERROR,
        OFF
    }

    /**
     * Logs a message with some metadata to the standard output.
     *
     * @param logLevel The type of the message.
     * @param className The name of the class where the logger is used.
     * @param methodName The name of the method in which the logger is used.
     * @param message The custom message you want to log.
     */
    public static void log(Level logLevel, String className, String methodName, String message) {
        String level = switch(logLevel) {
            case OFF -> ConsoleColors.WHITE_UNDERLINED + "[OFF]";
            case INFO -> ConsoleColors.CYAN_UNDERLINED + "[INFO]";
            case WARNING -> ConsoleColors.YELLOW_UNDERLINED + "[WARNING]";
            case ERROR -> ConsoleColors.RED_UNDERLINED + "[ERROR]";
        };
        level += ConsoleColors.RESET;

        LocalDateTime dateTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy/HH:mm:ss");
        String formattedDateTime = dateTime.format(formatter);

        System.out.println(level + " | " + formattedDateTime + " | "  + className + ":" + methodName + ":" + getLineNumber() + " | " + message);
    }

    /**
     * Clears the console, works for all mainstream OS's.
     */
    public static void clearConsole() {
        final String os = System.getProperty("os.name");
        if (os.contains("Windows")) {
            try {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } catch (InterruptedException | IOException e) {
                throw new RuntimeException(e);
            }
        }
        else {
            try {
                Runtime.getRuntime().exec(new String[]{"clear"});
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /** @return The line number of the code that ran this method
     * @author Brian_Entei */
    public static int getLineNumber() {
        return ___8drrd3148796d_Xaf();
    }

    /** This methods name is ridiculous on purpose to prevent any other method
     * names in the stack trace from potentially matching this one.
     *
     * @return The line number of the code that called the method that called
     *         this method(Should only be called by getLineNumber()).
     * @author Brian_Entei */
    private static int ___8drrd3148796d_Xaf() {
        boolean thisOne = false;
        int thisOneCountDown = 2;
        StackTraceElement[] elements = Thread.currentThread().getStackTrace();
        for(StackTraceElement element : elements) {
            String methodName = element.getMethodName();
            int lineNum = element.getLineNumber();
            if(thisOne && (thisOneCountDown == 0)) {
                return lineNum;
            } else if(thisOne) {
                thisOneCountDown--;
            }
            if(methodName.equals("___8drrd3148796d_Xaf")) {
                thisOne = true;
            }
        }
        return -1;
    }
}