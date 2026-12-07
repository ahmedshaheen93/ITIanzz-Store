package eg.gov.iti.jets.controller.product;

import eg.gov.iti.jets.model.Category;
import eg.gov.iti.jets.model.Image;
import eg.gov.iti.jets.model.Product;
import eg.gov.iti.jets.service.CategoryService;
import eg.gov.iti.jets.service.ImageService;
import eg.gov.iti.jets.service.ProductService;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

@MultipartConfig(maxFileSize = 1024 * 1024 * 4)
@WebServlet(name = "update-product", urlPatterns = {"/update-product"})
public class UpdateProductController extends HttpServlet {

    private static final long serialVersionUID = -7444454604349503026L;

    private ProductService productService;
    private CategoryService categoryService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        productService = (ProductService) getServletContext().getAttribute("productService");
        categoryService = (CategoryService) getServletContext().getAttribute("categoryService");
        String idParam = req.getParameter("id");
        Product product = null;
        try {
            product = idParam == null ? null : productService.findById(Long.valueOf(idParam));
        } catch (NumberFormatException e) {
            // handled below
        }
        if (product == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("product", product);
        List<Category> allCategories = categoryService.getAllCategories();
        req.setAttribute("allCategories", allCategories);
        req.getRequestDispatcher("update-product.jsp").include(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        productService = (ProductService) getServletContext().getAttribute("productService");
        categoryService = (CategoryService) getServletContext().getAttribute("categoryService");
        Product product;
        try {
            product = productService.findById(Long.parseLong(req.getParameter("productId")));
        } catch (NumberFormatException e) {
            product = null;
        }
        if (product == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String productName = req.getParameter("productName");
        String description = req.getParameter("description");
        String manufacturingName = req.getParameter("manufacturingName");
        String manufacturingDate = req.getParameter("manufacturingDate");
        String expirationDate = req.getParameter("expirationDate");
        String quantity = req.getParameter("quantity");
        String buyPrice = req.getParameter("buyPrice");
        String sellPrice = req.getParameter("sellPrice");

        String[] categories = req.getParameterValues("categories");
        List<Category> categoryList = new ArrayList<>();
        if (categories != null) {
            for (String categoryId : categories) {
                Category category = categoryService.getCategoryById(Long.valueOf(categoryId));
                if (category != null) {
                    categoryList.add(category);
                }
            }
        }
        ImageService imageService = (ImageService) getServletContext().getAttribute("imageService");
        String userHomeDir = System.getProperty("user.home") + "/iti-store/images";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        Set<Image> allImages = imageService.saveImage(userHomeDir, req.getParts());

        product.setProductName(productName);
        product.setDescription(description);
        product.setManufacturingName(manufacturingName);
        product.setManufacturingDate(LocalDate.parse(manufacturingDate, formatter));
        if (expirationDate != null && !expirationDate.trim().isEmpty()) {
            product.setExpirationDate(LocalDate.parse(expirationDate, formatter));
        } else {
            product.setExpirationDate(null);
        }
        product.setQuantity(Integer.parseInt(quantity));
        // keep the current images unless new ones were uploaded
        if (!allImages.isEmpty()) {
            product.setPrimaryImage(allImages.stream().findFirst().get());
        }
        product.setBuyPrice(Double.parseDouble(buyPrice));
        product.setSellPrice(Double.parseDouble(sellPrice));

        if (!allImages.isEmpty()) {
            product.getImages().clear();
            product.getImages().addAll(allImages);
        }
        product.getCategories().clear();
        product.getCategories().addAll(categoryList);
        Product product1 = productService.updateProduct(product);
        resp.sendRedirect("view-product?id=" + product1.getProductId());
    }
}
