package com.example.apigateway.controller;

import com.example.apigateway.service.AggregateService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.client.WebClient;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(VertxExtension.class)
class AggregateControllerTest {

    @Test
    void testAggregateSuccess(Vertx vertx, VertxTestContext ctx) {

        AggregateService mockService = mock(AggregateService.class);

        JsonObject mockResponse = new JsonObject()
                .put("post_title", "Test Title")
                .put("author_name", "Test User");

        when(mockService.aggregateData(anyString()))
                .thenReturn(Future.succeededFuture(mockResponse));

        Router router = Router.router(vertx);

        AggregateController controller = new AggregateController(mockService);
        controller.registerRoutes(router);

        vertx.createHttpServer()
                .requestHandler(router)
                .listen(9000)
                .onSuccess(server -> {

                    WebClient client = WebClient.create(vertx);

                    client.get(9000, "localhost", "/aggregate")
                            .send(ar -> {

                                if (ar.succeeded()) {

                                    assertEquals(200, ar.result().statusCode());

                                    JsonObject body = ar.result().bodyAsJsonObject();

                                    assertEquals("Test Title", body.getString("post_title"));
                                    assertEquals("Test User", body.getString("author_name"));

                                    ctx.completeNow();

                                } else {
                                    ctx.failNow(ar.cause());
                                }
                            });

                })
                .onFailure(ctx::failNow);
    }

    @Test
    void testAggregateFailure(Vertx vertx, VertxTestContext ctx) {

        AggregateService mockService = mock(AggregateService.class);

        when(mockService.aggregateData(anyString()))
                .thenReturn(Future.failedFuture("Service error"));

        Router router = Router.router(vertx);

        AggregateController controller = new AggregateController(mockService);
        controller.registerRoutes(router);

        vertx.createHttpServer()
                .requestHandler(router)
                .listen(9001)
                .onSuccess(server -> {

                    WebClient client = WebClient.create(vertx);

                    client.get(9001, "localhost", "/aggregate")
                            .send(ar -> {

                                if (ar.succeeded()) {

                                    assertEquals(500, ar.result().statusCode());

                                    JsonObject body = ar.result().bodyAsJsonObject();

                                    assertEquals("Failed to fetch APIs",
                                            body.getString("error"));

                                    ctx.completeNow();

                                } else {
                                    ctx.failNow(ar.cause());
                                }
                            });

                })
                .onFailure(ctx::failNow);
    }
}