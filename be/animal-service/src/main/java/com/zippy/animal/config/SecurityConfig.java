package com.zippy.animal.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zippy.animal.constant.*;
import com.zippy.animal.filter.AuthAuthenticationFilter;
import com.zippy.animal.security.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import java.util.List;

@Configuration @EnableMethodSecurity @EnableConfigurationProperties(AnimalProperties.class)
public class SecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthClient auth, ObjectMapper mapper,
            RestAuthenticationEntryPoint entry, RestAccessDeniedHandler denied,
            @Qualifier("corsConfigurationSource") CorsConfigurationSource cors) throws Exception {
        return http.csrf(c -> c.disable()).cors(c -> c.configurationSource(cors))
            .sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .requestCache(c -> c.disable()).formLogin(c -> c.disable()).httpBasic(c -> c.disable()).logout(c -> c.disable())
            .exceptionHandling(c -> c.authenticationEntryPoint(entry).accessDeniedHandler(denied))
            .authorizeHttpRequests(c -> c
                .requestMatchers(HttpMethod.GET, UrlConstants.HEALTH, UrlConstants.HEALTH_RESOURCES,
                    UrlConstants.SWAGGER_UI, UrlConstants.SWAGGER_UI_RESOURCES,
                    UrlConstants.API_DOCS, UrlConstants.API_DOCS_RESOURCES).permitAll()
                .requestMatchers(UrlConstants.ANIMALS, UrlConstants.ANIMAL_RESOURCES)
                    .hasAuthority(SecurityConstants.HPA_STAFF_AUTHORITY)
                .anyRequest().denyAll())
            .addFilterBefore(new AuthAuthenticationFilter(auth, entry, mapper), UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(AnimalProperties properties) {
        var config = new CorsConfiguration();
        List<String> origins = properties.corsAllowedOrigins() == null ? List.of() : properties.corsAllowedOrigins();
        if (origins.stream().anyMatch(origin -> origin.contains("*"))) throw new IllegalStateException("CORS origins must be explicit");
        config.setAllowedOrigins(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of(SecurityConstants.AUTHORIZATION_HEADER, "Content-Type"));
        config.setExposedHeaders(List.of("Location"));
        config.setAllowCredentials(false);
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration(UrlConstants.ALL_PATHS, config);
        return source;
    }
}
