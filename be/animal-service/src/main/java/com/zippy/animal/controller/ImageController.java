package com.zippy.animal.controller;

import com.zippy.animal.service.ImageStorageService;
import com.zippy.animal.base.ApiResponse;
import com.zippy.animal.constant.UrlConstants;
import lombok.RequiredArgsConstructor;
import static com.zippy.animal.constant.AnimalMessages.SUCCESS;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController @RequiredArgsConstructor
@RequestMapping(UrlConstants.IMAGES)
@SecurityRequirement(name = "bearerAuth")
public class ImageController {
    private final ImageStorageService storage;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<List<String>> upload(@RequestPart("files") List<MultipartFile> files) {
        return ApiResponse.ok(SUCCESS, storage.upload(files));
    }

    @GetMapping(UrlConstants.IMAGE_NAME)
    public ResponseEntity<Resource> read(@PathVariable String name) {
        Resource resource = storage.read(name);
        return ResponseEntity.ok().contentType(name.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG)
            .header("Content-Disposition", "inline; filename=\"" + name + "\"")
            .cacheControl(CacheControl.noStore()).body(resource);
    }
}
