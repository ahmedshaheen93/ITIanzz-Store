package eg.gov.iti.jets.utilty;

import java.security.SecureRandom;

public class RandomPassword {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALPHA_NUMERIC_STRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    public static String getRandomPassword(int count) {
        StringBuilder builder = new StringBuilder();
        while (count-- != 0) {
            int character = RANDOM.nextInt(ALPHA_NUMERIC_STRING.length());
            builder.append(ALPHA_NUMERIC_STRING.charAt(character));
        }
        return builder.toString();
    }
}
