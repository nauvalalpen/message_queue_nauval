package com.messagequeue.core;

import java.util.Objects;

/**
 * Represents an HTTP API response with status code and message.
 * This class is immutable.
 */
public final class ApiResponse {

    private final int statusCode;
    private final String message;

    /**
     * Constructs a new ApiResponse.
     *
     * @param statusCode the HTTP status code
     * @param message    the response message (must not be null)
     * @throws IllegalArgumentException if message is null or empty
     */
    public ApiResponse(int statusCode, String message) {
        this.statusCode = statusCode;
        this.message = Objects.requireNonNull(message, "message must not be null");
    }

    /**
     * Returns the HTTP status code.
     *
     * @return the status code
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * Returns the response message.
     *
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other)
            return true;
        if (other == null || getClass() != other.getClass())
            return false;
        ApiResponse that = (ApiResponse) other;
        return statusCode == that.statusCode && Objects.equals(message, that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(statusCode, message);
    }

    @Override
    public String toString() {
        return "ApiResponse{" + "statusCode=" + statusCode + ", message='" + message + '\'' + '}';
    }
}
