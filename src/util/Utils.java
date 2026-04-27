package util;

import java.util.UUID;

public class Utils
{
    /**
     * Checks if a given {@link UUID} {@link String} is a valid {@link UUID}.
     *
     * @param id The given {@link UUID} {@link String}.
     * @return If the {@link UUID} is valid.
     */
    public static boolean isValidUUID(String id) {
        try {
            UUID.fromString(id);
        } catch(IllegalArgumentException e) {
            return false;
        }
        return true;
    }

    /**
     * Takes a {@link String} array and converts it to a path, separated by slashes.
     *
     * @param arr An array of folders/chip names
     * @return A path, made from each element in {@code arr}
     */
    public static String arrayToPath(String[] arr) {
        StringBuilder builder = new StringBuilder();
        for(int i = 0; i < arr.length; i++) {
            builder.append(arr[i]);
            if(i < arr.length - 1) {
                builder.append("/");
            }
        }
        return builder.toString();
    }

    /**
     * Generates a {@link String} of spaces and returns it.
     *
     * @param length The number of spaces.
     * @return A {@link String} consisting of {@code length} number of spaces.
     */
    public static String getSpacer(int length) {
        String spacer = "";
        for(int i = 0; i < length; i++) {
            spacer = spacer.concat(" ");
        }
        return spacer;
    }
}
