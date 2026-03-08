package com.example.apigateway.client;

import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(VertxExtension.class)
public class ExternalApiClientTest {

    @Test
    void testFetchPostSuccess(Vertx vertx, VertxTestContext testContext) {

        JsonObject config = new JsonObject()
                .put("postApiUrl", "https://jsonplaceholder.typicode.com/posts/1")
                .put("userApiUrl", "https://jsonplaceholder.typicode.com/users/1");

        ExternalApiClient client = new ExternalApiClient(vertx, config);

        client.fetchPost("test-correlation-id")
                .onSuccess(response -> {

                    assertNotNull(response);
                    assertTrue(response.containsKey("title"));

                    testContext.completeNow();

                })
                .onFailure(testContext::failNow);
    }

    @Test
    void testFetchUserSuccess(Vertx vertx, VertxTestContext testContext) {

        JsonObject config = new JsonObject()
                .put("postApiUrl", "https://jsonplaceholder.typicode.com/posts/1")
                .put("userApiUrl", "https://jsonplaceholder.typicode.com/users/1");

        ExternalApiClient client = new ExternalApiClient(vertx, config);

        client.fetchUser("test-correlation-id")
                .onSuccess(response -> {

                    assertNotNull(response);
                    assertTrue(response.containsKey("name"));

                    testContext.completeNow();

                })
                .onFailure(testContext::failNow);
    }

    @Test
    void testCircuitBreakerFallback(Vertx vertx, VertxTestContext testContext) {

        JsonObject config = new JsonObject()
                .put("postApiUrl", "https://invalid-url")
                .put("userApiUrl", "https://invalid-url");

        ExternalApiClient client = new ExternalApiClient(vertx, config);

        client.fetchPost("fallback-test")
                .onSuccess(response -> {

                    assertEquals("Fallback Post Title", response.getString("title"));

                    testContext.completeNow();

                })
                .onFailure(testContext::failNow);
    }
}