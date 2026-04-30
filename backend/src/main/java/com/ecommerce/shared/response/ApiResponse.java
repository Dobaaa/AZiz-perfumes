package com.ecommerce.shared.response;

import java.util.List;

public record ApiResponse<T>(
        boolean success,
        T data,
        String message,
        List<String> errors
) {
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, data, message, List.of());
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null, List.of());
    }

    public static <T> ApiResponse<T> failure(String message, List<String> errors) {
        return new ApiResponse<>(false, null, message, errors == null ? List.of() : errors);
    }
}
