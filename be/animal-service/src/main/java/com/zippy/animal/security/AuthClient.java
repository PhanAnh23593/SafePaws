package com.zippy.animal.security;

import com.zippy.animal.exception.ErrorCode;

import com.zippy.animal.exception.AppException;
import com.zippy.animal.config.AnimalProperties;
import com.zippy.animal.constant.UrlConstants;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

/** Auth validates signature, expiration, password version and revocation, and returns current roles. */
@Component
public class AuthClient {
    private final RestClient client;
    public AuthClient(RestClient.Builder builder, AnimalProperties properties) {
        var transport = java.net.http.HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3))
            .followRedirects(java.net.http.HttpClient.Redirect.NEVER).build();
        var factory = new JdkClientHttpRequestFactory(transport);
        factory.setReadTimeout(Duration.ofSeconds(3));
        client = builder.baseUrl(properties.authServiceUrl()).requestFactory(factory).build();
    }

    public Identity authenticate(String token) {
        try {
            Envelope envelope = client.get().uri(UrlConstants.AUTH_PERMISSIONS)
                .headers(headers -> headers.setBearerAuth(token)).retrieve().body(Envelope.class);
            if (envelope == null || !envelope.success() || envelope.data() == null
                    || envelope.data().userId() == null || envelope.data().roles() == null
                    || envelope.data().roles().stream().anyMatch(java.util.Objects::isNull)) {
                throw new AppException(ErrorCode.AUTH_DEPENDENCY_UNAVAILABLE);
            }
            return envelope.data();
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 401 || ex.getStatusCode().value() == 403) {
                throw new AppException(ErrorCode.AUTH_UNAUTHORIZED);
            }
            throw new AppException(ErrorCode.AUTH_DEPENDENCY_UNAVAILABLE);
        } catch (RestClientException ex) {
            throw new AppException(ErrorCode.AUTH_DEPENDENCY_UNAVAILABLE);
        }
    }

    public record Identity(UUID userId, List<String> roles) {}
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    public record Envelope(boolean success, Identity data) {}
}
