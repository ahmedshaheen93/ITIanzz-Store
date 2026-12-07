package eg.gov.iti.jets.controller;

import eg.gov.iti.jets.exception.UserNotFoundException;
import eg.gov.iti.jets.model.dto.UserDto;
import eg.gov.iti.jets.service.UserService;
import eg.gov.iti.jets.config.filter.AuthFilter;
import eg.gov.iti.jets.service.impl.UserServiceImpl;
import eg.gov.iti.jets.utilty.ReadWriteCookei;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "login", urlPatterns = "/login")
public class LoginController extends HttpServlet {

    private static final long serialVersionUID = -1852098991598893531L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String notAuthorize = req.getParameter("authorize");
        String mail = req.getParameter("mail");
        if (notAuthorize != null) {
            req.setAttribute("errorMessage", "You dont have authority to view this page , please login as admin");
        }
        if (mail != null) {
            req.setAttribute("errorMessage", "If this email is registered, a password reset link has been sent. Please check your inbox");
        }
        req.getRequestDispatcher("login.jsp").include(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UserService userService = (UserService) getServletContext().getAttribute("userService");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        try {
            if (email != null && password != null) {
                UserDto user = userService.login(email, password);
                if (user != null) {
                    // new session id on login prevents session fixation
                    req.getSession();
                    req.changeSessionId();
                    req.getSession().setAttribute("user", user);
                    String token = userService.createLoginToken(email);
                    ReadWriteCookei.writeCookie(resp, AuthFilter.REMEMBER_ME_COOKIE, token,
                            UserServiceImpl.LOGIN_TOKEN_SECONDS, req.getContextPath());
                    resp.sendRedirect(req.getContextPath() + "/home");
                    return;
                }
            }
            req.setAttribute("errorMessage", "enter a vaild data");
        } catch (UserNotFoundException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", e.getMessage());
        }
        req.getRequestDispatcher("login.jsp").include(req, resp);
    }
}
