package eg.gov.iti.jets.utilty;

import javax.servlet.http.HttpServletRequest;

/**
 * Builds absolute links for emails.
 */
public final class AppUrl {

    private AppUrl() {
    }

    /**
     * @return the base URL from the {@code ITI_STORE_BASE_URL} environment variable
     * (or {@code iti.store.baseUrl} system property). Falls back to the request's
     * host, which a client can spoof, so set the variable in production to keep
     * reset links from pointing at an attacker's host.
     */
    public static String base(HttpServletRequest request) {
        String configured = System.getenv("ITI_STORE_BASE_URL");
        if (configured == null || configured.isBlank()) {
            configured = System.getProperty("iti.store.baseUrl");
        }
        if (configured != null && !configured.isBlank()) {
            return configured.endsWith("/") ? configured.substring(0, configured.length() - 1) : configured;
        }
        String url = request.getRequestURL().toString();
        return url.substring(0, url.length() - request.getRequestURI().length()) + request.getContextPath();
    }
}
