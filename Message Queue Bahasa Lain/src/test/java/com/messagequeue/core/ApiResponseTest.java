package com.messagequeue.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.assertj.core.api.Assertions.*;

@DisplayName("ApiResponse Test Suite")
class ApiResponseTest {

    @Test
    @DisplayName("should create valid API response")
    void testConstructValidResponse() {
        int statusCode = 200;
        String message = "Success";

        ApiResponse response = new ApiResponse(statusCode, message);

        assertThat(response.getStatusCode()).isEqualTo(statusCode);
        assertThat(response.getMessage()).isEqualTo(message);
    }

    @Test
    @DisplayName("should reject null message")
    void testNullMessage() {
        assertThatThrownBy(() -> new ApiResponse(200, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("should test equality between responses")
    void testEquality() {
        ApiResponse response1 = new ApiResponse(200, "Success");
        ApiResponse response2 = new ApiResponse(200, "Success");

        assertThat(response1).isEqualTo(response2);
    }

    @Test
    @DisplayName("should test inequality between responses")
    void testInequality() {
        ApiResponse response1 = new ApiResponse(200, "Success");
        ApiResponse response2 = new ApiResponse(500, "Error");

        assertThat(response1).isNotEqualTo(response2);
    }
}
