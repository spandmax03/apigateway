package com.example.apigateway.controller;

import com.example.apigateway.client.ExternalApiClient;
import com.example.apigateway.service.AggregateService;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class AggregateController {

    private static final Logger log = LoggerFactory.getLogger(AggregateController.class);

    private final AggregateService service;

    public AggregateController(AggregateService service) {
        this.service = service;
    }

    public void registerRoutes(Router router) {
        log.info("Registering route: GET /aggregate");
        router.get("/aggregate").handler(this::aggregate);
    }

    private void aggregate(RoutingContext ctx) {

        String correlationId = UUID.randomUUID().toString();

        log.info(
                "aggregate: REQUEST | correlationId={} method={} uri={} headers={} thread={}",
                correlationId,
                ctx.request().method(),
                ctx.request().uri(),
                ctx.request().headers(),
                Thread.currentThread().getName()
        );

        service.aggregateData(correlationId)
                .onSuccess(result -> {

                    ctx.response()
                            .putHeader("Content-Type", "application/json")
                            .putHeader("X-Correlation-ID", correlationId)
                            .setStatusCode(200)
                            .end(result.encodePrettily());

                    log.info(
                            "aggregate: RESPONSE | correlationId={} status=200 body={} thread={}",
                            correlationId,
                            result.encode(),
                            Thread.currentThread().getName()
                    );
                })
                .onFailure(error -> {

                    JsonObject err = new JsonObject()
                            .put("error", "Failed to fetch APIs")
                            .put("message", error.getMessage());

                    ctx.response()
                            .setStatusCode(500)
                            .putHeader("Content-Type", "application/json")
                            .putHeader("X-Correlation-ID", correlationId)
                            .end(err.encode());

                    log.error(
                            "aggregate: RESPONSE | correlationId={} status=500 error={} thread={}",
                            correlationId,
                            error.getMessage(),
                            Thread.currentThread().getName(),
                            error
                    );
                });
    }
}