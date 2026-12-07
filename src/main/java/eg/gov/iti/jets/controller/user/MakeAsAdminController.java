package eg.gov.iti.jets.controller.user;

import eg.gov.iti.jets.exception.UserNotFoundException;
import eg.gov.iti.jets.model.Role;
import eg.gov.iti.jets.model.dto.UserDto;
import eg.gov.iti.jets.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "make-as-admin", urlPatterns = {"/make-as-admin"})
public class MakeAsAdminController extends HttpServlet {

    private static final long serialVersionUID = -9136948782924948631L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // POST only: a GET link could be triggered by any page the admin visits (CSRF)

        UserService userService = (UserService) getServletContext().getAttribute("userService");
        String idParameter = req.getParameter("id");
        String adminParameter = req.getParameter("admin");
        if (idParameter != null && adminParameter != null) {

            Long id;
            try {
                id = Long.parseLong(idParameter);
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            Role role = Role.CUSTOMER_ROLE;
            try {
                UserDto user = userService.findUserById(id); // throws if the id is unknown
                if (adminParameter.equals("true")) {
                    role = Role.ADMIN_ROLE;
                }
                userService.updateUserRole(user.getEmail(), role);
            } catch (UserNotFoundException e) {
                e.printStackTrace();
            }
        }

        resp.sendRedirect("customers");
    }

}
