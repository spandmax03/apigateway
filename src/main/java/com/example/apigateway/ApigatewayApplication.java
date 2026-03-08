package com.example.apigateway;

import com.example.apigateway.client.ExternalApiClient;
import com.example.apigateway.controller.AggregateController;
import com.example.apigateway.service.AggregateService;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@SpringBootApplication
public class ApigatewayApplication {

	public static void main(String[] args) throws IOException {
        Vertx vertx = Vertx.vertx();
        Properties properties = new Properties();

        Router router = Router.router(vertx);

        InputStream input =
                ApigatewayApplication.class
                        .getClassLoader()
                        .getResourceAsStream("application.properties");

        properties.load(input);

        JsonObject config = new JsonObject()
                .put("postApiUrl", properties.getProperty("post.api.url"))
                .put("userApiUrl", properties.getProperty("user.api.url"));

        ExternalApiClient client = new ExternalApiClient(vertx, config);
        AggregateService service = new AggregateService(client);
        new AggregateController(service).registerRoutes(router);


        vertx.createHttpServer()
                .requestHandler(router)
                .listen(8080)
                .onSuccess(server ->
                        System.out.println("Server started on port 8080")
                );
    }
}
