package eg.gov.iti.jets.controller.order;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import eg.gov.iti.jets.exception.ProductQuantityLimitExceeded;
import eg.gov.iti.jets.exception.UserBalanceViolation;
import eg.gov.iti.jets.exception.UserNotFoundException;
import eg.gov.iti.jets.model.Order;
import eg.gov.iti.jets.model.dto.ProductDto;
import eg.gov.iti.jets.model.dto.ResponeMessage;
import eg.gov.iti.jets.model.dto.UserDto;
import eg.gov.iti.jets.service.OrderService;
import eg.gov.iti.jets.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "orders", urlPatterns = "/orders")
public class OrderController extends HttpServlet {

    private static final long serialVersionUID = -2688027528289014602L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UserDto userDto = (UserDto) req.getSession().getAttribute("user");
        if (userDto != null) {
            String productsPar = req.getParameter("products");
            if (productsPar != null) {
                Type listType = new TypeToken<ArrayList<ProductDto>>() {
                }.getType();
                List<ProductDto> productDtos;
                try {
                    productDtos = new Gson().fromJson(productsPar, listType);
                } catch (JsonParseException e) {
                    productDtos = null;
                }
                // merge duplicate lines and reject non-positive quantities
                Map<Long, Integer> quantities = new HashMap<>();
                boolean valid = productDtos != null && !productDtos.isEmpty();
                if (valid) {
                    for (ProductDto productDto : productDtos) {
                        if (productDto == null || productDto.getProductId() == null || productDto.getQuantity() <= 0) {
                            valid = false;
                            break;
                        }
                        quantities.merge(productDto.getProductId(), productDto.getQuantity(), Integer::sum);
                    }
                }
                if (!valid) {
                    writeError(resp, "invalid order data");
                    return;
                }
                OrderService orderService = (OrderService) getServletContext().getAttribute("orderService");

                try {
                    Order order = orderService.createOrder(userDto, quantities);
                    if (order != null) {
                        PrintWriter writer = resp.getWriter();
                        resp.setStatus(201);
                        UserService userService = (UserService) getServletContext().getAttribute("userService");
                        userDto = userService.findUserById(userDto.getUserId());
                        req.getSession().setAttribute("user", userDto);

                        ResponeMessage responeMessage = new ResponeMessage("successfully ordered", 201);

                        String json = new Gson().toJson(responeMessage);
                        writer.write(json);
                    }

                } catch (UserBalanceViolation | ProductQuantityLimitExceeded | UserNotFoundException ex) {
                    ex.printStackTrace();
                    writeError(resp, ex.getMessage());
//                        req.setAttribute("errorMessage", "successfully orderd");
//                        req.getRequestDispatcher("cart.jsp").include(req, resp);
//                    req.setAttribute("errorMessage", ex.getMessage());
//                    req.getRequestDispatcher("cart.jsp").include(req, resp);
                }

            }
        } else {
            PrintWriter writer = resp.getWriter();
            ResponeMessage responeMessage = new ResponeMessage("/iti-store/login", 302);
            String json = new Gson().toJson(responeMessage);
            resp.setStatus(302);
            writer.write(json);
        }
    }

    private void writeError(HttpServletResponse resp, String message) throws IOException {
        resp.setStatus(460);
        ResponeMessage responeMessage = new ResponeMessage(message, 460);
        resp.getWriter().write(new Gson().toJson(responeMessage));
    }
}
