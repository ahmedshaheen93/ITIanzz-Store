/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package eg.gov.iti.jets.config.filter;

import eg.gov.iti.jets.model.dto.UserDto;
import eg.gov.iti.jets.service.UserService;
import eg.gov.iti.jets.utilty.ReadWriteCookei;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * @author lts
 */
@WebFilter(urlPatterns = "/*")
public class AuthFilter implements Filter {

    /**
     * name of the signed remember-me cookie (see {@link eg.gov.iti.jets.utilty.SignedToken})
     */
    public static final String REMEMBER_ME_COOKIE = "remember";

    private static final List<String> PUBLIC_MACHES = Arrays.asList(
            "/login", "/index", "/home", "/products", "/cart", "/view-product", "/searchForProduct",
            "/forgetPassword", "/resetPassword", "/error",
            "/about", "/registration", "/feedback", "/fonts",
            "/images", "/include", "/scripts", "/style");

    /**
     * @param request  The servlet request we are processing
     * @param response The servlet response we are creating
     * @param chain    The filter chain we are processing
     * @throws IOException      if an input/output error occurs
     * @throws ServletException if a servlet error occurs
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        UserDto user = (UserDto) httpRequest.getSession().getAttribute("user");
        // read cookie from request
        Optional<String> userCookie = ReadWriteCookei.readCookie(REMEMBER_ME_COOKIE, httpRequest);
        // if request have a remember-me cookie
        boolean haveCookie = userCookie.isPresent() && !userCookie.get().trim().isEmpty();
        //public and does't have cookie Or login
        if ((checkPublic(httpRequest) && !haveCookie) || user != null) {
            chain.doFilter(request, response);
        }
        //public and have cookie
        else if (checkPublic(httpRequest) && haveCookie) {

            performUserCookie(userCookie.get(), request, response, chain);
        }
        // not auth
        else {
            goLogin(request, response);
        }
    }

    private boolean checkPublic(HttpServletRequest httpRequest) {
        boolean startsWith = false;
        String path = httpRequest.getRequestURI();
        if (path.equals(httpRequest.getContextPath() + "/")) {
            startsWith = true;
        } else {
            for (String publicPath : PUBLIC_MACHES) {
                if (path.startsWith(httpRequest.getContextPath() + publicPath)) {
                    startsWith = true;
                }
            }
        }
        return startsWith;
    }

    private void performUserCookie(String cookie, ServletRequest request, ServletResponse response,
                                   FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        UserDto user = null;
        try {
            UserService userService = (UserService) httpServletRequest.getServletContext().getAttribute("userService");
            // the cookie is a signed token; a forged, expired or outdated one gives null
            user = userService.findByLoginToken(cookie);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (user != null) {
            httpServletRequest.getSession().setAttribute("user", user);
        } else {
            // drop the bad cookie and continue as a guest; the page is public, so
            // redirecting to /login here would loop forever
            ReadWriteCookei.writeCookie((HttpServletResponse) response, REMEMBER_ME_COOKIE, "", 0,
                    httpServletRequest.getContextPath());
        }
        chain.doFilter(request, response);
    }

    private void goLogin(ServletRequest request, ServletResponse response) throws IOException {
        ((HttpServletResponse) response).sendRedirect(((HttpServletRequest) request).getContextPath() + "/login");
    }
}
