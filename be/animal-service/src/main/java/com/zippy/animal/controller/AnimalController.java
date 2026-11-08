package com.zippy.animal.controller;

import com.zippy.animal.service.AnimalService;
import com.zippy.animal.base.ApiResponse;
import com.zippy.animal.domain.dto.request.AnimalRequest;
import com.zippy.animal.domain.dto.response.*;
import com.zippy.animal.constant.UrlConstants;
import lombok.RequiredArgsConstructor;
import static com.zippy.animal.constant.AnimalMessages.SUCCESS;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

@RestController @RequiredArgsConstructor
@RequestMapping(UrlConstants.ANIMALS)
@Tag(name = "Animal profiles")
@SecurityRequirement(name = "bearerAuth")
public class AnimalController {
    private final AnimalService service;

    @GetMapping
    public ApiResponse<PageResponse<AnimalResponse>> list(
        @RequestParam(required = false) String q, @RequestParam(required = false) String loai,
        @RequestParam(required = false) String trangThaiNhanNuoi,
        @RequestParam(defaultValue = "false") boolean includeArchived,
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(SUCCESS, service.search(q, loai, trangThaiNhanNuoi, includeArchived, page, size));
    }

    @GetMapping(UrlConstants.ANIMAL_ID)
    public ApiResponse<AnimalResponse> get(@PathVariable String id) { return ApiResponse.ok(SUCCESS, service.get(id)); }

    @PostMapping
    public ResponseEntity<ApiResponse<AnimalResponse>> create(@Valid @RequestBody AnimalRequest request) {
        AnimalResponse data = service.create(request);
        return ResponseEntity.created(URI.create(UrlConstants.ANIMALS + "/" + data.maDongVat())).body(ApiResponse.ok(SUCCESS, data));
    }

    @PutMapping(UrlConstants.ANIMAL_ID)
    public ApiResponse<AnimalResponse> update(@PathVariable String id, @Valid @RequestBody AnimalRequest request) {
        return ApiResponse.ok(SUCCESS, service.update(id, request));
    }

    @GetMapping(UrlConstants.DELETION_PREVIEW)
    public ApiResponse<DeletionResponse> preview(@PathVariable String id) { return ApiResponse.ok(SUCCESS, service.deletionPreview(id)); }

    @DeleteMapping(UrlConstants.ANIMAL_ID)
    public ApiResponse<DeletionResponse> delete(@PathVariable String id,
        @RequestParam(defaultValue = "false") boolean confirmed) {
        return ApiResponse.ok(SUCCESS, service.delete(id, confirmed));
    }
}
