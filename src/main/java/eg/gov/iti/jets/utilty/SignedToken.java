package eg.gov.iti.jets.utilty;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * HMAC-signed tokens of the form {@code base64(email).expiry.base64(signature)}.
 * <p>
 * The signature covers a purpose string, the email, the expiry and the user's
 * current password hash, so a token:
 * <ul>
 *     <li>cannot be forged without the server secret,</li>
 *     <li>cannot be reused for a different purpose (login vs. password reset),</li>
 *     <li>stops working as soon as the user's password changes.</li>
 * </ul>
 * The secret is read from the {@code ITI_STORE_SECRET} environment variable or the
 * {@code iti.store.secret} system property. If neither is set, a random secret is
 * generated at startup, which means tokens do not survive a restart.
 */
public final class SignedToken {

    public static final String PURPOSE_LOGIN = "login";
    public static final String PURPOSE_PASSWORD_RESET = "password-reset";

    private static final Logger logger = Logger.getLogger(SignedToken.class.getName());
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();
    private static final byte[] SECRET = loadSecret();

    private SignedToken() {
    }

    public static String create(String purpose, String email, String passwordHash, long validForSeconds) {
        long expiry = Instant.now().getEpochSecond() + validForSeconds;
        String encodedEmail = ENCODER.encodeToString(email.getBytes(StandardCharsets.UTF_8));
        return encodedEmail + "." + expiry + "." + sign(purpose, email, expiry, passwordHash);
    }

    /**
     * @return the email inside the token, without checking the signature. Use it
     * only to look up the user, then call {@link #verify}.
     */
    public static Optional<String> readEmail(String token) {
        if (token == null) {
            return Optional.empty();
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return Optional.empty();
        }
        try {
            return Optional.of(new String(DECODER.decode(parts[0]), StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public static boolean verify(String token, String purpose, String email, String passwordHash) {
        if (token == null || email == null || passwordHash == null) {
            return false;
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return false;
        }
        long expiry;
        try {
            expiry = Long.parseLong(parts[1]);
        } catch (NumberFormatException e) {
            return false;
        }
        if (Instant.now().getEpochSecond() > expiry) {
            return false;
        }
        Optional<String> tokenEmail = readEmail(token);
        if (tokenEmail.isEmpty() || !tokenEmail.get().equals(email)) {
            return false;
        }
        String expected = sign(purpose, email, expiry, passwordHash);
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                parts[2].getBytes(StandardCharsets.UTF_8));
    }

    private static String sign(String purpose, String email, long expiry, String passwordHash) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET, "HmacSHA256"));
            String payload = purpose + "\n" + email + "\n" + expiry + "\n" + passwordHash;
            return ENCODER.encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HmacSHA256 not available", e);
        }
    }

    private static byte[] loadSecret() {
        String secret = System.getenv("ITI_STORE_SECRET");
        if (secret == null || secret.isBlank()) {
            secret = System.getProperty("iti.store.secret");
        }
        if (secret != null && !secret.isBlank()) {
            return secret.getBytes(StandardCharsets.UTF_8);
        }
        logger.warning("ITI_STORE_SECRET is not set; using a random secret. "
                + "Remember-me cookies and reset links will stop working after a restart.");
        byte[] random = new byte[32];
        new SecureRandom().nextBytes(random);
        return random;
    }
}
