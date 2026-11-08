package com.zippy.animal;

import com.zippy.animal.exception.AppException;
import com.zippy.animal.security.AuthClient;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.client.RestClient;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import static org.assertj.core.api.Assertions.*;

class AuthClientTest {
    private HttpServer server;
    private AuthClient client;
    private int status = 200;
    private String body;
    private final AtomicReference<String> authorization = new AtomicReference<>();

    @BeforeEach void setup() throws Exception {
        body = "{\"success\":true,\"message\":\"Current permissions\",\"data\":{\"userId\":\"00000000-0000-4000-8000-000000000001\",\"roles\":[\"ROLE_HPA_STAFF\"]}}";
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/auth/permissions", exchange -> {
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            try (var out = exchange.getResponseBody()) { out.write(bytes); }
        });
        server.start();
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
            .enable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        var builder = RestClient.builder().messageConverters(converters -> {
            converters.removeIf(c -> c instanceof org.springframework.http.converter.json.MappingJackson2HttpMessageConverter);
            converters.add(new org.springframework.http.converter.json.MappingJackson2HttpMessageConverter(mapper));
        });
        client = new AuthClient(builder, new com.zippy.animal.config.AnimalProperties(
            "http://127.0.0.1:" + server.getAddress().getPort(), java.util.List.of(), "unused", 25000000));
    }

    @AfterEach void stop() { server.stop(0); }

    @Test void readsPermissionsAndForwardsOnlyBearerToken() {
        assertThat(client.authenticate("test-token").roles()).containsExactly("ROLE_HPA_STAFF");
        assertThat(authorization.get()).isEqualTo("Bearer test-token");
    }

    @ParameterizedTest @ValueSource(ints = {401, 403})
    void rejectsInvalidOrRevokedCredentials(int upstreamStatus) {
        status = upstreamStatus;
        assertThatThrownBy(() -> client.authenticate("revoked")).isInstanceOfSatisfying(AppException.class,
            ex -> { assertThat(ex.getErrorCode().getStatus().value()).isEqualTo(401); assertThat(ex.getErrorCode().name()).isEqualTo("AUTH_UNAUTHORIZED"); });
    }

    @ParameterizedTest @ValueSource(ints = {404, 500, 503})
    void reportsAuthDependencyFailure(int upstreamStatus) {
        status = upstreamStatus;
        assertUnavailable();
    }

    @ParameterizedTest @ValueSource(strings = {"null", "{}", "not-json", "{\"success\":false}", "{\"success\":true,\"data\":{\"roles\":[]}}"})
    void malformedIdentityFailsClosed(String upstreamBody) {
        body = upstreamBody;
        assertUnavailable();
    }

    @Test void connectionFailureFailsClosed() {
        server.stop(0);
        assertUnavailable();
    }

    private void assertUnavailable() {
        assertThatThrownBy(() -> client.authenticate("test-token")).isInstanceOfSatisfying(AppException.class,
            ex -> { assertThat(ex.getErrorCode().getStatus().value()).isEqualTo(503); assertThat(ex.getErrorCode().name()).isEqualTo("AUTH_DEPENDENCY_UNAVAILABLE"); });
    }
}
