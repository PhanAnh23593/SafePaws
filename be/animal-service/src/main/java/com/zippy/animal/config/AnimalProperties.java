package com.zippy.animal.config;

import jakarta.validation.constraints.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import java.util.List;

@Validated @ConfigurationProperties(prefix = "animal")
public record AnimalProperties(@NotBlank String authServiceUrl, List<String> corsAllowedOrigins,
                               @NotBlank String uploadDirectory, @Min(1) long maxImagePixels) {}
