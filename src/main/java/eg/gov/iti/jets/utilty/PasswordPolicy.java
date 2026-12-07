package eg.gov.iti.jets.utilty;

/**
 * Same rule the registration form enforces: at least 8 characters with a digit,
 * a lowercase and an uppercase letter.
 */
public final class PasswordPolicy {

    private static final String REGEX = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{8,}$";

    private PasswordPolicy() {
    }

    public static boolean isValid(String password) {
        return password != null && password.matches(REGEX);
    }
}
