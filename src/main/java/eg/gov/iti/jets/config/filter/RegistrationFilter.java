package eg.gov.iti.jets.config.filter;

import eg.gov.iti.jets.service.UserService;
import eg.gov.iti.jets.utilty.PasswordPolicy;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Validates the registration form on the server. On failure the form is shown
 * again with one message per invalid field and the user's input kept
 * (except passwords).
 */
@WebFilter("/registration")
public class RegistrationFilter implements Filter {

    /** letters in any language, plus space ' . - (e.g. "O'Neil-Smith", "محمد") */
    private static final String NAME = "^\\p{L}[\\p{L}\\p{M} '.-]{0,49}$";
    /** letters and digits, plus common punctuation (e.g. "6 October", "Al-Giza") */
    private static final String PLACE = "^[\\p{L}\\p{N}][\\p{L}\\p{M}\\p{N} '.,()-]{0,79}$";
    /** like PLACE, also allowing # and / (e.g. "12/3 Tahrir St., Apt #4") */
    private static final String STREET = "^[\\p{L}\\p{N}][\\p{L}\\p{M}\\p{N} '.,()#/-]{0,119}$";
    /** optional +, then digits with optional spaces, dashes or parentheses */
    private static final String PHONE = "^\\+?[0-9][0-9 ()-]{5,19}$";
    private static final String EMAIL = "^[_A-Za-z0-9-+]+(\\.[_A-Za-z0-9-+]+)*@"
            + "[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,})$";
    private static final String ZIP_CODE = "^\\d{5}(?:[-\\s]\\d{4})?$";

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        if (request.getMethod().equalsIgnoreCase("post")) {
            // must be set before the first getParameter() so non-ASCII names survive
            if (request.getCharacterEncoding() == null) {
                request.setCharacterEncoding("UTF-8");
            }

            Map<String, String> errors = new LinkedHashMap<>();
            check(errors, request, "firstname", NAME, "First name may contain only letters, spaces, ' . -");
            check(errors, request, "lastname", NAME, "Last name may contain only letters, spaces, ' . -");

            String email = trimmed(request, "email");
            if (email == null || !email.matches(EMAIL)) {
                errors.put("email", "Enter a valid email address");
            } else if (!isEmailUnique(email, request.getServletContext())) {
                errors.put("email", "This email is already registered");
            }

            String password = request.getParameter("password");
            if (!PasswordPolicy.isValid(password)) {
                errors.put("password", "Password needs at least 8 characters, with a digit, a lowercase and an uppercase letter");
            } else if (!password.equals(request.getParameter("confirmPassword"))) {
                errors.put("confirmPassword", "Passwords do not match");
            }

            String phone = trimmed(request, "phone");
            if (phone == null || !phone.matches(PHONE) || phone.replaceAll("\\D", "").length() < 7) {
                errors.put("phone", "Enter a valid phone number (digits, optionally starting with +)");
            }

            if (!isValidBirthDate(trimmed(request, "birthdate"))) {
                errors.put("birthdate", "Enter a valid birth date in the past");
            }

            check(errors, request, "country", PLACE, "Country contains invalid characters");
            check(errors, request, "state", PLACE, "State contains invalid characters");
            check(errors, request, "city", PLACE, "City contains invalid characters");
            check(errors, request, "street", STREET, "Street contains invalid characters");
            check(errors, request, "zipcode", ZIP_CODE, "Zip code must be 5 digits (optionally followed by -1234)");

            if (!errors.isEmpty()) {
                request.setAttribute("errors", errors);
                request.getRequestDispatcher("registration.jsp").forward(request, servletResponse);
                return;
            }
        }
        filterChain.doFilter(servletRequest, servletResponse);
    }

    private void check(Map<String, String> errors, HttpServletRequest request, String field, String regex, String message) {
        String value = trimmed(request, field);
        if (value == null || !value.matches(regex)) {
            errors.put(field, message);
        }
    }

    private String trimmed(HttpServletRequest request, String field) {
        String value = request.getParameter(field);
        return value == null ? null : value.trim();
    }

    private boolean isEmailUnique(String email, ServletContext context) {
        UserService userService = (UserService) context.getAttribute("userService");
        return userService.findByEmail(email) == null;
    }

    private boolean isValidBirthDate(String birthDate) {
        if (birthDate == null) {
            return false;
        }
        try {
            LocalDate date = LocalDate.parse(birthDate);
            return date.isBefore(LocalDate.now()) && date.isAfter(LocalDate.now().minusYears(130));
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
