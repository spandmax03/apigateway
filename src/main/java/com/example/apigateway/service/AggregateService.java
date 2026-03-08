package com.example.apigateway.service;

import com.example.apigateway.client.ExternalApiClient;
import io.vertx.core.CompositeFuture;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AggregateService {

    private static final Logger log = LoggerFactory.getLogger(AggregateService.class);

    private final ExternalApiClient client;

    public AggregateService(ExternalApiClient externalApiClient) {
        this.client = externalApiClient;
        log.info("AggregateService initialized");
    }

    public Future<JsonObject> aggregateData(String correlationId) {

        log.info("aggregateData: {} :Starting aggregation process on thread: {}", correlationId,Thread.currentThread().getName());

        Future<JsonObject> postFuture = client.fetchPost(correlationId);
        Future<JsonObject> userFuture = client.fetchUser(correlationId);

        log.info("aggregateData: {} : Both async API calls triggered (Post API + User API)",correlationId);

        return CompositeFuture.all(postFuture, userFuture)
                .map(result -> {

                    log.info("aggregateData: {} : Both API responses received. Processing aggregation.",correlationId);

                    JsonObject post = postFuture.result();
                    JsonObject user = userFuture.result();

                    JsonObject response = new JsonObject()
                            .put("post_title", post.getString("title"))
                            .put("author_name", user.getString("name"));

                    log.info("aggregateData: {} Aggregation successful: {}",correlationId, response.encode());

                    return response;
                })
                .onFailure(error -> {
                    log.error("aggregateData: {} : Error during aggregation: {} ",correlationId, error.getMessage(), error);
                });
    }
}