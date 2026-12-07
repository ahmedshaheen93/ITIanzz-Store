package eg.gov.iti.jets.service.impl;

import eg.gov.iti.jets.model.Image;
import eg.gov.iti.jets.repository.ImageRepository;
import eg.gov.iti.jets.repository.impl.ImageRepositoryImpl;
import eg.gov.iti.jets.service.ImageService;

import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.util.*;

public class ImageServiceImpl implements ImageService {
    private static ImageServiceImpl instance;
    private ImageRepository imageRepository = ImageRepositoryImpl.getInstance();

    protected ImageServiceImpl() {
    }

    public static synchronized ImageServiceImpl getInstance() {
        instance = Objects.requireNonNullElseGet(instance, ImageServiceImpl::new);
        return instance;
    }

    @Override
    public Image findById(Long id) {
        return imageRepository.findById(id);
    }

    @Override
    public Set<Image> saveImage(String path, Collection<Part> parts) throws IOException {
//        String userHomeDir = System.getProperty("user.home");
//        String path = userHomeDir + File.separator + "Code.java";
//        String uploadPath = "/tmp/upload";
        File uploadDir = new File(path);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        Map<String, String> savedPaths = new HashMap<>(0);
        for (Part part : parts) {
            String fileName = null;
            String savePath = null;
            fileName = getFileName(part);
            if (fileName != null && !fileName.isBlank()) {
                // never trust the client's file name as a path: keep only the base name
                // and prefix a random id so uploads cannot escape the folder or
                // overwrite each other
                String safeName = UUID.randomUUID() + "_" + sanitize(fileName);
                savePath = uploadDir.toPath().resolve(safeName).toString();
                part.write(savePath);
                savedPaths.put(safeName, savePath);
            }
        }
        Set<Image> images = new HashSet<>(0);
        savedPaths.forEach((key, value) -> {
            Image image = new Image();
            image.setImageName(key);
            image.setImagePath(value);
            image.setImageType("jpg");
            image = imageRepository.save(image);
            images.add(image);
        });

        return images;

    }

    private String getFileName(Part part) {
        return part.getSubmittedFileName();
    }

    private String sanitize(String fileName) {
        // strip any directory part (both separators, since browsers differ)
        String baseName = fileName.substring(Math.max(fileName.lastIndexOf('/'), fileName.lastIndexOf('\\')) + 1);
        String cleaned = baseName.replaceAll("[^A-Za-z0-9._-]", "_");
        if (cleaned.isBlank() || cleaned.chars().allMatch(c -> c == '.')) {
            cleaned = "image";
        }
        return cleaned.length() > 100 ? cleaned.substring(cleaned.length() - 100) : cleaned;
    }
}
