package eg.gov.iti.jets.controller.user;

import eg.gov.iti.jets.service.UserService;
import eg.gov.iti.jets.utilty.PasswordPolicy;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Second step of "forgot password": the user opens the emailed link, which
 * carries a signed one-time token, and chooses a new password.
 */
@WebServlet(name = "resetPassword", urlPatterns = "/resetPassword")
public class ResetPasswordController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("token", req.getParameter("token"));
        req.getRequestDispatcher("reset-password.jsp").include(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String token = req.getParameter("token");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        if (!PasswordPolicy.isValid(password) || !password.equals(confirmPassword)) {
            req.setAttribute("token", token);
            req.setAttribute("errorMessage", "passwords must match and have at least 8 characters, "
                    + "a digit, a lowercase and an uppercase letter");
            req.getRequestDispatcher("reset-password.jsp").include(req, resp);
            return;
        }
        UserService userService = (UserService) getServletContext().getAttribute("userService");
        if (userService.resetPassword(token, password)) {
            resp.sendRedirect(req.getContextPath() + "/login");
        } else {
            req.setAttribute("errorMessage", "this reset link is invalid or has expired, please request a new one");
            req.getRequestDispatcher("forgetPassword.jsp").include(req, resp);
        }
    }
}
