package com.zippy.animal.service.impl;

import com.zippy.animal.exception.ErrorCode;

import com.zippy.animal.exception.AppException;
import com.zippy.animal.config.AnimalProperties;
import com.zippy.animal.constant.AnimalConstants;
import com.zippy.animal.constant.UrlConstants;
import com.zippy.animal.service.ImageStorageService;
import org.springframework.core.io.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.*;
import java.nio.file.*;
import java.util.*;

@Service
public class LocalImageStorageService implements ImageStorageService {
    private final Path root;
    private final long maxPixels;

    public LocalImageStorageService(AnimalProperties properties) throws IOException {
        this.root = Path.of(properties.uploadDirectory()).toAbsolutePath().normalize();
        this.maxPixels = properties.maxImagePixels();
        Files.createDirectories(root);
    }

    @Override public List<String> upload(List<MultipartFile> files) {
        if (files == null || files.isEmpty() || files.size() > AnimalConstants.MAX_IMAGES) {
            throw new AppException(ErrorCode.INVALID_IMAGES);
        }
        List<Path> written = new ArrayList<>();
        try {
            List<String> urls = new ArrayList<>();
            for (MultipartFile file : files) {
                byte[] content = file.getBytes();
                String extension = validate(content);
                String name = UUID.randomUUID() + "." + extension;
                Path path = root.resolve(name);
                // Generated names and CREATE_NEW prevent overwrite/path traversal.
                try (OutputStream output = Files.newOutputStream(path, StandardOpenOption.CREATE_NEW)) {
                    written.add(path);
                    output.write(content);
                }
                urls.add(UrlConstants.IMAGES + "/" + name);
            }
            return List.copyOf(urls);
        } catch (IOException | RuntimeException ex) {
            for (Path path : written) {
                try { Files.deleteIfExists(path); } catch (IOException ignored) { /* May be reclaimed by maintenance. */ }
            }
            if (ex instanceof AppException api) throw api;
            throw new AppException(ErrorCode.IMAGE_STORAGE_UNAVAILABLE);
        }
    }

    private String validate(byte[] content) {
        // Inspect bytes, not client filename or MIME type. Bound decoded size before allocating pixels.
        try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(content))) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw invalid();
            var reader = readers.next();
            try {
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!format.equals("jpeg") && !format.equals("png")) throw invalid();
                reader.setInput(input);
                long pixels = (long) reader.getWidth(0) * reader.getHeight(0);
                if (pixels <= 0 || pixels > maxPixels) throw invalid();
                if (reader.read(0) == null) throw invalid();
                return format.equals("jpeg") ? "jpg" : "png";
            } finally { reader.dispose(); }
        } catch (IOException | IllegalArgumentException ex) { throw invalid(); }
    }

    @Override public Resource read(String name) {
        if (!name.matches("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}\\.(jpg|png)")) {
            throw new AppException(ErrorCode.IMAGE_NOT_FOUND);
        }
        Path path = root.resolve(name).normalize();
        if (!path.startsWith(root) || !Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
            throw new AppException(ErrorCode.IMAGE_NOT_FOUND);
        }
        return new FileSystemResource(path);
    }

    private AppException invalid() { return new AppException(ErrorCode.INVALID_IMAGES); }
}
