package com.messagequeue.producer;

import com.messagequeue.core.ApiResponse;
import com.messagequeue.core.NotificationMessage;
import com.messagequeue.exception.InvalidMessageException;
import com.messagequeue.exception.MessagePublicationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.Instant;
import java.util.Objects;

/**
 * HTTP REST controller for publishing notifications.
 * Handles incoming HTTP requests and delegates to the NotificationPublisher.
 * 
 * Single Responsibility: Handle HTTP requests for publishing notifications.
 */
@Controller
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);
    private final NotificationPublisher publisher;

    /**
     * Constructs a new NotificationController.
     *
     * @param publisher the notification publisher (must not be null)
     */
    public NotificationController(NotificationPublisher publisher) {
        this.publisher = Objects.requireNonNull(publisher, "publisher must not be null");
    }

    /**
     * HTTP POST endpoint to publish a notification.
     *
     * @param requestDto the incoming request data
     * @return the API response with status code and message
     */
    @PostMapping("/publish")
    @ResponseBody
    public ApiResponse publishNotification(@RequestBody PublishRequestDto requestDto) {
        try {
            validateRequest(requestDto);

            NotificationMessage message = new NotificationMessage(
                    requestDto.orderId,
                    requestDto.userId,
                    requestDto.content,
                    Instant.now());

            publisher.publish(message);
            return new ApiResponse(200, "Message published successfully");
        } catch (InvalidMessageException e) {
            logger.warn("Invalid message received: {}", e.getMessage());
            return new ApiResponse(400, "Invalid request: " + e.getMessage());
        } catch (MessagePublicationException e) {
            logger.error("Failed to publish message", e);
            return new ApiResponse(500, "Failed to publish message");
        } catch (Exception e) {
            logger.error("Unexpected error during publication", e);
            return new ApiResponse(500, "Internal server error");
        }
    }

    /**
     * Validates the incoming request.
     *
     * @param request the request to validate
     * @throws InvalidMessageException if validation fails
     */
    private void validateRequest(PublishRequestDto request) throws InvalidMessageException {
        if (request == null) {
            throw new InvalidMessageException("Request body is required");
        }
        if (request.orderId == null || request.orderId.trim().isEmpty()) {
            throw new InvalidMessageException("orderId is required");
        }
        if (request.userId == null || request.userId.trim().isEmpty()) {
            throw new InvalidMessageException("userId is required");
        }
        if (request.content == null || request.content.trim().isEmpty()) {
            throw new InvalidMessageException("content is required");
        }
    }

    /**
     * DTO for incoming publish requests.
     */
    public static class PublishRequestDto {
        public String orderId;
        public String userId;
        public String content;
    }
}
