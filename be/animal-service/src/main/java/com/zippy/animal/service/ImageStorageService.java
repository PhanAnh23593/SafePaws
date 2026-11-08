package com.zippy.animal.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface ImageStorageService {
    List<String> upload(List<MultipartFile> files);
    Resource read(String name);
}
