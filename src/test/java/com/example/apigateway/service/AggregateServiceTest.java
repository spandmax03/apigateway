package com.example.apigateway.service;

import com.example.apigateway.client.ExternalApiClient;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(VertxExtension.class)
class AggregateServiceTest {

    @Test
    void testAggregateSuccess(Vertx vertx, VertxTestContext testContext) {

        ExternalApiClient mockClient = mock(ExternalApiClient.class);

        JsonObject postResponse = new JsonObject()
                .put("title", "Test Post");

        JsonObject userResponse = new JsonObject()
                .put("name", "Test User");

        when(mockClient.fetchPost(anyString()))
                .thenReturn(Future.succeededFuture(postResponse));

        when(mockClient.fetchUser(anyString()))
                .thenReturn(Future.succeededFuture(userResponse));

        AggregateService service = new AggregateService(mockClient);

        service.aggregateData("test-correlation")
                .onSuccess(result -> {

                    assertEquals("Test Post", result.getString("post_title"));
                    assertEquals("Test User", result.getString("author_name"));

                    testContext.completeNow();
                })
                .onFailure(testContext::failNow);
    }

    @Test
    void testAggregateFailure(Vertx vertx, VertxTestContext testContext) {

        ExternalApiClient mockClient = mock(ExternalApiClient.class);

        when(mockClient.fetchPost(anyString()))
                .thenReturn(Future.failedFuture("API failed"));

        when(mockClient.fetchUser(anyString()))
                .thenReturn(Future.succeededFuture(
                        new JsonObject().put("name", "User")
                ));

        AggregateService service = new AggregateService(mockClient);

        service.aggregateData("test-correlation")
                .onFailure(error -> {

                    assertEquals("API failed", error.getMessage());

                    testContext.completeNow();
                })
                .onSuccess(res ->
                        testContext.failNow(new RuntimeException("Should fail")));
    }
}