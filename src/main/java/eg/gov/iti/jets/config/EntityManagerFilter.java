package eg.gov.iti.jets.config;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import java.io.IOException;

/**
 * Closes the request thread's EntityManager once the request (including any
 * JSP rendering) is complete, so no persistence state leaks between requests.
 */
@WebFilter(urlPatterns = "/*")
public class EntityManagerFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            chain.doFilter(request, response);
        } finally {
            ConnectionToDB.closeCurrentEntityManager();
        }
    }
}
