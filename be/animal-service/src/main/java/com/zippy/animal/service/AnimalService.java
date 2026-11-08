package com.zippy.animal.service;

import com.zippy.animal.domain.dto.request.AnimalRequest;
import com.zippy.animal.domain.dto.response.*;

public interface AnimalService {
    PageResponse<AnimalResponse> search(String query, String species, String status,
                                       boolean includeArchived, int page, int size);
    AnimalResponse get(String id);
    AnimalResponse create(AnimalRequest request);
    AnimalResponse update(String id, AnimalRequest request);
    DeletionResponse deletionPreview(String id);
    DeletionResponse delete(String id, boolean confirmed);
}
