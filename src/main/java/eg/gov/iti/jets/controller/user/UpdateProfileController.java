package eg.gov.iti.jets.controller.user;


import eg.gov.iti.jets.config.filter.AuthFilter;
import eg.gov.iti.jets.exception.UserNotFoundException;
import eg.gov.iti.jets.service.impl.UserServiceImpl;
import eg.gov.iti.jets.utilty.PasswordPolicy;
import eg.gov.iti.jets.utilty.ReadWriteCookei;
import eg.gov.iti.jets.model.Address;
import eg.gov.iti.jets.model.Image;
import eg.gov.iti.jets.model.dto.UserDto;
import eg.gov.iti.jets.service.ImageService;
import eg.gov.iti.jets.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Set;

@MultipartConfig(maxFileSize = 1024 * 1024 * 4)
@WebServlet(name = "updateProfile", urlPatterns = "/update-profile")
public class UpdateProfileController extends HttpServlet {

    private static final long serialVersionUID = -445796056010951061L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

//        UserService userService = (UserService) getServletContext().getAttribute("userService");
//        int id = Integer.parseInt(req.getParameter("id"));
//        try {
//            User userById = userService.findUserById(id);
//            req.setAttribute("user", userById);
//        } catch (UserNotFoundException e) {
//            e.printStackTrace();
//            req.setAttribute("errorMessage", e.getMessage());
//        }
//

        req.getRequestDispatcher("update-profile.jsp").include(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String phone = req.getParameter("phone");
        String password = req.getParameter("password");
        String birthDate = req.getParameter("birthDate");
        String firstName = req.getParameter("firstName");
        String lastName = req.getParameter("lastName");
        String country = req.getParameter("country");
        String city = req.getParameter("city");
        String zipCode = req.getParameter("zipCode");
        String state = req.getParameter("state");
        String street = req.getParameter("street");
        Part userImage = req.getPart("image");
        UserService userService = (UserService) getServletContext().getAttribute("userService");
//        try {
//            User user = userService.findUserById(id);

        Address address = new Address();
        address.setCountry(country);
        address.setCity(city);
        address.setZipCode(zipCode);
        address.setState(state);
        address.setStreet(street);

        UserDto user = (UserDto) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        // email is the login identity (EMAIL column is not updatable), so it is not
        // taken from the form; balance, role and orders are never taken from the form
        UserDto changes = new UserDto();
        changes.setFirstName(firstName);
        changes.setLastName(lastName);
        changes.setPhone(phone);
        changes.setAddress(address);
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            changes.setBirthDate(LocalDate.parse(birthDate, formatter).toString());
        } catch (NullPointerException | DateTimeParseException e) {
            resp.sendRedirect("error.jsp");
            return;
        }
        if (password != null && !password.isBlank() && !PasswordPolicy.isValid(password)) {
            resp.sendRedirect("error.jsp");
            return;
        }

        Long imageId = null;
        if (userImage != null && userImage.getSubmittedFileName() != null
                && !userImage.getSubmittedFileName().isBlank()) {
            ImageService imageService = (ImageService) getServletContext().getAttribute("imageService");
            String userHomeDir = System.getProperty("user.home") + "/iti-store/images";
            Set<Image> images = imageService.saveImage(userHomeDir, req.getParts());
            imageId = images.stream().findFirst().map(Image::getImageId).orElse(null);
        }

        try {
            // blank password keeps the current one
            UserDto updated = userService.updateProfile(user.getUserId(), changes, imageId, password);
            req.getSession().setAttribute("user", updated);
            if (password != null && !password.isBlank()) {
                // the password hash changed, so the old remember-me cookie is now invalid
                ReadWriteCookei.writeCookie(resp, AuthFilter.REMEMBER_ME_COOKIE,
                        userService.createLoginToken(updated.getEmail()),
                        UserServiceImpl.LOGIN_TOKEN_SECONDS, req.getContextPath());
            }
        } catch (UserNotFoundException e) {
            e.printStackTrace();
            resp.sendRedirect("error.jsp");
            return;
        }
//        } catch (UserNotFoundException e) {
//            e.printStackTrace();
//        }
        resp.sendRedirect("view-profile");
    }
}