package eg.gov.iti.jets.controller;

import eg.gov.iti.jets.model.Product;
import eg.gov.iti.jets.model.Review;
import eg.gov.iti.jets.model.User;
import eg.gov.iti.jets.model.dto.UserDto;
import eg.gov.iti.jets.service.ProductService;
import eg.gov.iti.jets.service.ReviewService;
import eg.gov.iti.jets.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@WebServlet(name = "reviewProduct", urlPatterns = "/reviewProduct")
public class ReviewController extends HttpServlet {

    private static final long serialVersionUID = 6559796700532568696L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ReviewService reviewService = ((ReviewService) getServletContext().getAttribute("reviewService"));
        String productId = req.getParameter("productId");
        Product product = new Product();
        product.setProductId(Long.parseLong(productId));
        /*String userId = req.getParameter("userId");
        User user = new User();
        user.setUserId(Long.parseLong(userId));*/
        List<Review> byProduct = reviewService.findByProduct(product);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ReviewService reviewService = ((ReviewService) getServletContext().getAttribute("reviewService"));
        ProductService productService = (ProductService) getServletContext().getAttribute("productService");


        String productId = req.getParameter("productId");
//        ProductService productService = (ProductService) getServletContext().getAttribute("productService");
//        ReviewService reviewService = (ReviewService) getServletContext().getAttribute("reviewService");
        UserDto userDto = ((UserDto) req.getSession().getAttribute("user"));
        String reviewMessage = req.getParameter("reviewMessage");
        String reviewStars = req.getParameter("reviewStars");
        if (userDto == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        Product product;
        int stars;
        try {
            product = productService.findById(Long.parseLong(productId));
            stars = Integer.parseInt(reviewStars);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        if (product == null || product.isDeleted() || stars < 1 || stars > 5
                || reviewMessage == null || reviewMessage.isBlank()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        UserService userService = (UserService) getServletContext().getAttribute("userService");
        User user = userService.findById(userDto.getUserId());

        Review review = new Review(user, product, reviewMessage, LocalDateTime.now(), stars);
        product.addReview(review);
        review = reviewService.createReview(review);
        if (review.getReviewId() != null && review.getReviewId() > 0) {
            resp.sendRedirect(req.getContextPath() + "/view-product?id=" + product.getProductId());
        } else {
            resp.setStatus(403);
        }

    }
}
