package com.zippy.animal.domain.dto.response;

import java.util.List;

public record PageResponse<T>(List<T> content, int page, int size, long totalElements, long totalPages) {
    public static <T> PageResponse<T> of(List<T> content, int page, int size, long count) {
        return new PageResponse<>(content, page, size, count, (count + size - 1) / size);
    }
}
