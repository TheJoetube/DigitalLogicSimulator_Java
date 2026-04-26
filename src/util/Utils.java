package util;

import java.util.UUID;

public class Utils
{
    public static boolean isValidUUID(String id) {
        try {
            UUID.fromString(id);
        } catch(IllegalArgumentException e) {
            return false;
        }
        return true;
    }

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
}
