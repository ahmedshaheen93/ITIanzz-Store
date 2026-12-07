package eg.gov.iti.jets.controller.product;

import eg.gov.iti.jets.model.Product;
import eg.gov.iti.jets.service.ProductService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "DeleteProduct", urlPatterns = {"/deleteProduct"})
public class DeleteProduct extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // POST only: a GET link could be triggered by any page the admin visits (CSRF)

        ProductService productService = (ProductService) getServletContext().getAttribute("productService");
        String idParam = req.getParameter("id");
        try {
            Product product = idParam == null ? null : productService.findById(Long.parseLong(idParam));
            if (product != null) {
                productService.remveProduct(product);
            }
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/products");
    }
}
