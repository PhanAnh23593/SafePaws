package com.zippy.animal.util;

import com.zippy.animal.exception.ErrorCode;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zippy.animal.exception.AppException;
import com.zippy.animal.constant.AnimalConstants;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.util.List;

@Component
public class ImageReferences {
    private final ObjectMapper mapper;
    public ImageReferences(ObjectMapper mapper) { this.mapper = mapper; }

    public String encode(List<String> images) {
        var values = images == null ? List.<String>of() : images;
        if (values.size() > AnimalConstants.MAX_IMAGES || values.stream().anyMatch(v -> !valid(v))) {
            throw new AppException(ErrorCode.INVALID_IMAGE_REFERENCES);
        }
        try { return mapper.writeValueAsString(values); }
        catch (JsonProcessingException ex) { throw new IllegalStateException(ex); }
    }

    public List<String> decode(String stored) {
        if (stored == null || stored.isBlank()) return List.of();
        // Existing seed data uses one URL; new records use a JSON array in the same TEXT column.
        if (!stored.stripLeading().startsWith("[")) return List.of(stored);
        try { return mapper.readValue(stored, new TypeReference<List<String>>() {}); }
        catch (JsonProcessingException ex) { throw new IllegalStateException("Invalid stored image array", ex); }
    }

    private boolean valid(String value) {
        if (value == null || value.isBlank()) return false;
        if (value.matches("/api/animals/images/[a-f0-9-]{36}\\.(jpg|png)")) return true;
        try {
            URI uri = URI.create(value);
            return ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                && uri.getHost() != null && uri.getUserInfo() == null;
        } catch (IllegalArgumentException ex) { return false; }
    }
}
