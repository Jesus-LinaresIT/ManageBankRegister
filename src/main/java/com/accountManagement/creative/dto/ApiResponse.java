package com.accountManagement.creative.dto;

import java.time.Instant;

public record ApiResponse<T>(
        String status,
        String message,
        T data,
        Instant timestamp
) {
    public static <T> ApiResponse<T> ok(String message, T data){
        return new ApiResponse<>("success", message, data, Instant.now());
    }
}
