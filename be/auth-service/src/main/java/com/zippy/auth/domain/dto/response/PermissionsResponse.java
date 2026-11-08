package com.zippy.auth.domain.dto.response;

import java.util.List;
import java.util.UUID;

public record PermissionsResponse(UUID userId, List<String> roles) {}
