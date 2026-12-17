package com.flowershop.image;

import com.flowershop.common.ApiException;
import net.coobird.thumbnailator.Thumbnails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;

/** Checks, saves and deletes image files in backend/uploads. The database keeps only the path. */
@Service
public class ImageService {
    private static final Logger log = LoggerFactory.getLogger(ImageService.class);
    private static final Map<String, String> EXTENSIONS = Map.of("jpeg", "jpg", "png", "png", "webp", "webp");
    private static final int MAX_SIDE = 8000;
    private static final long MAX_PIXELS = 40_000_000;      // larger images would use too much memory
    private static final int SMALL_SIDE = 600;

    private final Path root;

    public ImageService(@Value("${app.upload-dir}") String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    /**
     * Saves the image and a small copy, and returns the path for the database,
     * such as "products/8f3c2a.webp". If the transaction fails, the files are deleted again.
     */
    public String save(MultipartFile file, ImageFolder folder) {
        byte[] content = read(file);
        String extension = checkImage(content);
        String path = folder.folderName() + "/" + UUID.randomUUID().toString().replace("-", "") + "." + extension;
        deleteAfterRollback(path);
        try {
            Path target = root.resolve(path);
            Files.createDirectories(target.getParent());
            Files.write(target, content, StandardOpenOption.CREATE_NEW);
            saveSmallCopy(target);
            return path;
        } catch (ApiException e) {
            delete(path);
            throw e;
        } catch (IOException | RuntimeException e) {
            delete(path);
            throw new IllegalStateException("The image could not be saved", e);
        }
    }

    /** Deletes the old file, but only after the database has saved the new path. */
    public void deleteAfterCommit(String path) {
        if (path == null) return;
        onTransactionEnd(path, TransactionSynchronization.STATUS_COMMITTED);
    }

    /** The address of the large image, or null. */
    public String url(String path) {
        return path == null ? null : "/images/" + path;
    }

    /** The address of the small copy. Without a small copy, the large image is used. */
    public String smallUrl(String path) {
        if (path == null) return null;
        for (String extension : new String[]{".jpg", ".png"}) {
            String small = smallPath(path, extension);
            if (Files.exists(root.resolve(small))) return url(small);
        }
        return url(path);
    }

    private static byte[] read(MultipartFile file) {
        if (file.isEmpty()) throw ApiException.badRequest("INVALID_IMAGE", "សូមជ្រើសរើសរូបភាព");
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new IllegalStateException("The upload could not be read", e);
        }
    }

    /** Looks at the real content, not the file name, and returns the correct file extension. */
    private static String checkImage(byte[] content) {
        try (var input = ImageIO.createImageInputStream(new ByteArrayInputStream(content))) {
            var readers = ImageIO.getImageReaders(input);
            if (readers.hasNext()) {
                ImageReader reader = readers.next();
                try {
                    String extension = EXTENSIONS.get(reader.getFormatName().toLowerCase());
                    if (extension != null) {
                        reader.setInput(input);
                        checkSize(reader.getWidth(0), reader.getHeight(0));
                        return extension;
                    }
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException | IndexOutOfBoundsException e) {
            log.info("An upload was refused: {}", e.getMessage());
        }
        throw ApiException.badRequest("INVALID_IMAGE", "ទទួលយកតែរូបភាព JPG, PNG និង WebP ប៉ុណ្ណោះ");
    }

    private static void checkSize(int width, int height) {
        if (width > MAX_SIDE || height > MAX_SIDE || (long) width * height > MAX_PIXELS)
            throw ApiException.badRequest("IMAGE_TOO_LARGE", "ទំហំរូបភាពធំពេក");
    }

    private static void saveSmallCopy(Path original) throws IOException {
        BufferedImage image;
        try {
            image = Thumbnails.of(original.toFile()).scale(1).asBufferedImage();    // also turns phone photos upright
        } catch (IOException | RuntimeException e) {
            throw ApiException.badRequest("INVALID_IMAGE", "ឯកសាររូបភាពខូច");
        }
        if (image.getWidth() > SMALL_SIDE || image.getHeight() > SMALL_SIDE) {
            image = Thumbnails.of(image).size(SMALL_SIDE, SMALL_SIDE).asBufferedImage();
        }
        boolean transparent = image.getColorModel().hasAlpha();
        String extension = transparent ? ".png" : ".jpg";
        Path small = original.resolveSibling(smallPath(original.getFileName().toString(), extension));
        Thumbnails.of(image).scale(1).outputQuality(0.85)
                .outputFormat(extension.substring(1)).toFile(small.toFile());
    }

    /** "products/8f3c2a.webp" becomes "products/8f3c2a_small.jpg". */
    private static String smallPath(String path, String extension) {
        return path.substring(0, path.lastIndexOf('.')) + "_small" + extension;
    }

    private void deleteAfterRollback(String path) {
        if (TransactionSynchronizationManager.isSynchronizationActive())
            onTransactionEnd(path, TransactionSynchronization.STATUS_ROLLED_BACK);
    }

    private void onTransactionEnd(String path, int wantedStatus) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == wantedStatus) delete(path);
            }
        });
    }

    private void delete(String path) {
        try {
            Files.deleteIfExists(root.resolve(path));
            Files.deleteIfExists(root.resolve(smallPath(path, ".jpg")));
            Files.deleteIfExists(root.resolve(smallPath(path, ".png")));
        } catch (IOException e) {
            log.warn("The image {} could not be deleted: {}", path, e.getMessage());
        }
    }
}
