
package com.example.practice6;

import com.example.practice6.client.ExternalUserClient;
import com.example.practice6.config.ExternalApiProperties;
import com.example.practice6.config.RestClientConfig;
import com.example.practice6.dto.UserResponse;
import com.example.practice6.service.UserService;

import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    @Test
    void shouldReturnFallbackWhenExternalServiceStops()
            throws Exception {

        // Arrange: start a local external HTTP server

        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0),
                0
        );

        server.createContext("/users/1", exchange -> {

            String json = """
                    {
                        "id": 1,
                        "name": "Test User",
                        "email": "test@example.com"
                    }
                    """;

            byte[] response =
                    json.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type",
                    "application/json"
            );

            exchange.sendResponseHeaders(
                    200,
                    response.length
            );

            try (var output = exchange.getResponseBody()) {
                output.write(response);
            }
        });

        server.start();

        int port = server.getAddress().getPort();

        ExternalApiProperties properties =
                new ExternalApiProperties(
                        "http://127.0.0.1:" + port,
                        Duration.ofSeconds(1),
                        Duration.ofSeconds(1)
                );

        RestClient restClient = new RestClientConfig()
                .externalRestClient(properties);

        ExternalUserClient client =
                new ExternalUserClient(restClient);

        UserService service = new UserService(client);

        try {

            // Act: external service is available

            UserResponse success = service.getUserById(1L);

            // Assert: normal response

            assertEquals(1L, success.id());
            assertEquals("Test User", success.name());
            assertEquals("EXTERNAL", success.source());

        } finally {

            // Stop the external service

            server.stop(0);
        }

        // Act: call the same service after shutdown

        UserResponse fallback = service.getUserById(1L);

        // Assert: fallback response

        assertNotNull(fallback);
        assertEquals(1L, fallback.id());

        assertEquals(
                "User information unavailable",
                fallback.name()
        );

        assertNull(fallback.email());
        assertEquals("FALLBACK", fallback.source());
    }
}
