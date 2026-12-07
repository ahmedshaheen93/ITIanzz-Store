package eg.gov.iti.jets.controller.scratchcard;

import eg.gov.iti.jets.model.User;
import eg.gov.iti.jets.model.dto.UserDto;
import eg.gov.iti.jets.service.ScratchCardRequestService;
import eg.gov.iti.jets.service.ScratchCardService;
import eg.gov.iti.jets.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "scratchCard", urlPatterns = "/scratchCard")
public class ScratchCardController extends HttpServlet {

    private static final long serialVersionUID = -7021389694221174888L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String number = req.getParameter("number");
        UserDto userDto = (UserDto) req.getSession().getAttribute("user");
        if (number != null && userDto != null) {
            ScratchCardService scratchCardService = (ScratchCardService) req.getServletContext().getAttribute("scratchCardService");
            // validate, credit and invalidate in one transaction; only the user who
            // requested the card can redeem it
            Double userBalance = scratchCardService.redeem(number.trim(), userDto.getUserId());
            if (userBalance != null) {
                //balance updated
                userDto.setBalance(userBalance);
//                    req.getRequestDispatcher("/view-profile").forward(req, resp);
                resp.sendRedirect("view-profile");
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("not vaild card number");
            }
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("not vaild card number");
        }
    }

    /**
     * user request a card
     *
     * @param req
     * @param resp
     * @throws ServletException
     * @throws IOException
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String balance = req.getParameter("amount");
        UserDto userDto = (UserDto) req.getSession().getAttribute("user");
        Double amount = parseAmount(balance);
        if (amount != null && userDto != null) {
            ScratchCardRequestService scratchCardRequestService = (ScratchCardRequestService) req.getServletContext().getAttribute("scratchCardRequestService");
            UserService userService = (UserService) req.getServletContext().getAttribute("userService");
            User user = userService.findById(userDto.getUserId());
            Boolean requestBalance = scratchCardRequestService.requestBalance(user, amount);
            resp.getWriter().write("{\"requestBalance\":" + requestBalance + "}");
        } else {
            resp.setStatus(460);
            resp.getWriter().write("{\"error\":" + true + "}");
        }

    }

    /**
     * @return the amount if it is a positive finite number, otherwise null
     */
    private Double parseAmount(String value) {
        if (value == null) {
            return null;
        }
        try {
            double amount = Double.parseDouble(value.trim());
            return (Double.isFinite(amount) && amount > 0) ? amount : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
