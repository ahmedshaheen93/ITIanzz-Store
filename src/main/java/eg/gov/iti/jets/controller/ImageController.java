package eg.gov.iti.jets.controller;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import eg.gov.iti.jets.model.Image;
import eg.gov.iti.jets.service.ImageService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "images", urlPatterns = "/images")
public class ImageController extends HttpServlet {

    private static final long serialVersionUID = 5461635420883008671L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String imageId = req.getParameter("imageId");
        ImageService imageService = (ImageService) getServletContext().getAttribute("imageService");
        Image image = null;
        try {
            image = imageService.findById(Long.parseLong(imageId));
        } catch (NumberFormatException e) {
            // fall through to 404
        }
        if (image == null || image.getImagePath() == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        writeFileOnResponse(resp, image);

    }

    private void writeFileOnResponse(HttpServletResponse response, Image image) throws IOException {
        Path file = Paths.get(image.getImagePath());
        if (!Files.isRegularFile(file)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String contentType = getServletContext().getMimeType(file.getFileName().toString());
        if (contentType == null || !contentType.startsWith("image/")) {
            // unknown or non-image types are only ever offered as a download
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"image\"");
        } else {
            response.setContentType(contentType);
        }
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setContentLengthLong(Files.size(file));
        // binary data must go through the output stream, not a character Writer
        try (OutputStream out = response.getOutputStream()) {
            Files.copy(file, out);
        }
    }

}
