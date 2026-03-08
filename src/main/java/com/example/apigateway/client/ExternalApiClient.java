package com.example.apigateway.client;

import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;
import io.vertx.circuitbreaker.CircuitBreaker;
import io.vertx.circuitbreaker.CircuitBreakerOptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExternalApiClient {

    private static final Logger log = LoggerFactory.getLogger(ExternalApiClient.class);

    private final WebClient webClient;
    private final String postApiUrl;
    private final String userApiUrl;
    private final CircuitBreaker circuitBreaker;

    public ExternalApiClient(Vertx vertx, JsonObject config) {

        this.webClient = WebClient.create(vertx);

        this.postApiUrl = config.getString("postApiUrl");
        this.userApiUrl = config.getString("userApiUrl");

        this.circuitBreaker = CircuitBreaker.create(
                "external-api-circuit-breaker",
                vertx,
                new CircuitBreakerOptions()
                        .setMaxFailures(3) // open circuit after 3 failures
                        .setTimeout(5000) // request timeout
                        .setFallbackOnFailure(true)
                        .setResetTimeout(10000) // try again after 10s
        );

        log.info("ExternalApiClient initialized with Circuit Breaker");
    }

    public Future<JsonObject> fetchPost(String correlationId) {

        log.info("fetchPost: {} : Calling Post API asynchronously: {}", correlationId, postApiUrl);

        return circuitBreaker.execute(promise -> {
            webClient
                    .getAbs(postApiUrl)
                    .send(ar -> {
                        if (ar.succeeded()) {
                            JsonObject body = ar.result().bodyAsJsonObject();
                            log.info("fetchPost: {} : Post API response received {}", correlationId, body);
                            promise.complete(body);
                        } else {
                            log.error("fetchPost: {} : Post API failed {}", correlationId, ar.cause().getMessage());
                            promise.fail(ar.cause());
                        }
                    });

        }).map(response->(JsonObject) response)
                .recover(error -> {
            log.warn("fetchPost: {} : Circuit breaker fallback triggered", correlationId);
            return Future.succeededFuture(
                    new JsonObject().put("title", "Fallback Post Title")
            );
        });
    }

    public Future<JsonObject> fetchUser(String correlationId) {
        log.info("fetchUser: {} : Calling User API asynchronously: {}", correlationId, userApiUrl);
        return circuitBreaker.execute(promise -> {
            webClient
                    .getAbs(userApiUrl)
                    .send(ar -> {
                        if (ar.succeeded()) {
                            JsonObject body = ar.result().bodyAsJsonObject();
                            log.info("fetchUser: {} : User API response received {}", correlationId, body);
                            promise.complete(body);
                        } else {
                            log.error("fetchUser: {} : User API failed {}", correlationId, ar.cause().getMessage());
                            promise.fail(ar.cause());
                        }
                    });

        }).map(response->(JsonObject) response)
                .recover(error -> {
            log.warn("fetchUser: {} : Circuit breaker fallback triggered", correlationId);
            return Future.succeededFuture(
                    new JsonObject().put("name", "Fallback User")
            );
        });
    }
}