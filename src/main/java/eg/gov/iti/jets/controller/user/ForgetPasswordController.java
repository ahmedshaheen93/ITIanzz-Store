package eg.gov.iti.jets.controller.user;

import eg.gov.iti.jets.model.dto.UserDto;
import eg.gov.iti.jets.service.MailService;
import eg.gov.iti.jets.service.UserService;
import eg.gov.iti.jets.utilty.AppUrl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "forgetPassword", urlPatterns = "/forgetPassword")
public class ForgetPasswordController extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("forgetPassword.jsp").include(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        UserService userService = (UserService) getServletContext().getAttribute("userService");
        // the password is NOT changed here; the user gets a signed one-time link
        String token = userService.createPasswordResetToken(email == null ? null : email.trim());
        if (token != null) {
            UserDto user = userService.findByEmail(email.trim());
            MailService mailService = (MailService) getServletContext().getAttribute("mailService");
            String resetLink = AppUrl.base(req) + "/resetPassword?token="
                    + URLEncoder.encode(token, StandardCharsets.UTF_8);
            mailService.sendPasswordResetMail(user, resetLink);
        }
        // same answer whether or not the email exists, so accounts cannot be enumerated
        resp.sendRedirect(req.getContextPath() + "/login?mail=true");
    }
}
