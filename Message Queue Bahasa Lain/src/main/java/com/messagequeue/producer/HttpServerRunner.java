package com.messagequeue.producer;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * Simple HTTP server runner using Java's built-in HttpServer.
 * Handles incoming HTTP requests and delegates to the NotificationController.
 */
public class HttpServerRunner {

    private static final Logger logger = LoggerFactory.getLogger(HttpServerRunner.class);
    private final NotificationController controller;
    private final int port;
    private HttpServer httpServer;

    /**
     * Constructs an HTTP server runner.
     *
     * @param controller the controller to handle requests
     * @param port       the port to listen on
     */
    public HttpServerRunner(NotificationController controller, int port) {
        this.controller = controller;
        this.port = port;
    }

    /**
     * Starts the HTTP server.
     *
     * @throws IOException if server startup fails
     */
    public void start() throws IOException {
        httpServer = HttpServer.create(new InetSocketAddress(port), 0);
        httpServer.createContext("/publish", new PublishHandler(controller));
        httpServer.setExecutor(null); // Default thread pool executor
        httpServer.start();
        logger.info("HTTP Server started on port {}", port);
    }

    /**
     * Stops the HTTP server.
     */
    public void stop() {
        if (httpServer != null) {
            httpServer.stop(0);
            logger.info("HTTP Server stopped");
        }
    }

    /**
     * HTTP handler for the /publish endpoint.
     */
    private static class PublishHandler implements HttpHandler {

        private final NotificationController controller;
        private final Gson gson = new Gson();

        PublishHandler(NotificationController controller) {
            this.controller = controller;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"statusCode\": 405, \"message\": \"Method not allowed\"}");
                return;
            }

            try {
                // Parse request body
                String requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                NotificationController.PublishRequestDto request = gson.fromJson(requestBody,
                        NotificationController.PublishRequestDto.class);

                // Process request
                com.messagequeue.core.ApiResponse response = controller.publishNotification(request);

                // Send response
                String responseBody = gson.toJson(response);
                sendResponse(exchange, response.getStatusCode(), responseBody);
            } catch (Exception e) {
                logger.error("Error handling request", e);
                sendResponse(exchange, 500, "{\"statusCode\": 500, \"message\": \"Internal server error\"}");
            }
        }

        private void sendResponse(HttpExchange exchange, int statusCode, String body) throws IOException {
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            byte[] responseBytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(statusCode, responseBytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(responseBytes);
            }
        }
    }
}
