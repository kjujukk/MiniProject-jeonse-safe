package org.cloud.jeonse.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ApiResponse<T> {

    private final boolean success;
    private final String message;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final String errorCode;

    private final T data;

    // 기본 성공 응답
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(
            true,
            "요청이 정상적으로 처리되었습니다.",
            null,
            data
        );
    }

    // 메시지를 지정한 성공 응답
    public static <T> ApiResponse<T> success(
            String message, T data) {

        return new ApiResponse<>(
            true, message, null, data
        );
    }

    // 오류 응답
    public static <T> ApiResponse<T> error(
            String errorCode, String message) {

        return new ApiResponse<>(
            false, message, errorCode, null
        );
    }
}