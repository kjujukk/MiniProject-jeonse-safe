package org.cloud.jeonse.exception;

import org.cloud.jeonse.dto.ApiResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 서비스 로직에서 발생한 예외
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(
            BusinessException e) {

        ErrorCode errorCode = e.getErrorCode();

        return ResponseEntity
            .status(errorCode.getStatus())
            .body(ApiResponse.error(
                errorCode.name(),
                e.getMessage()
            ));
    }

    // 잘못된 입력값
    @ExceptionHandler({
        IllegalArgumentException.class,
        MissingServletRequestParameterException.class,
        MethodArgumentTypeMismatchException.class,
        HttpMessageNotReadableException.class,
        MethodArgumentNotValidException.class
    })
    public ResponseEntity<ApiResponse<Void>> handleInvalidInput(
            Exception e) {

        ErrorCode errorCode = ErrorCode.INVALID_INPUT;

        return ResponseEntity
            .status(errorCode.getStatus())
            .body(ApiResponse.error(
                errorCode.name(),
                errorCode.getMessage()
            ));
    }

    // 존재하지 않는 URL
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(
            NoResourceFoundException e) {

        ErrorCode errorCode = ErrorCode.NOT_FOUND;

        return ResponseEntity
            .status(errorCode.getStatus())
            .body(ApiResponse.error(
                errorCode.name(),
                errorCode.getMessage()
            ));
    }

    // 그 외 Spring MVC 예외
    @ExceptionHandler(
        org.springframework.web.ErrorResponseException.class
    )
    public ResponseEntity<ApiResponse<Void>> handleWebException(
            org.springframework.web.ErrorResponseException e) {

        return ResponseEntity
            .status(e.getStatusCode())
            .body(ApiResponse.error(
                "HTTP_" + e.getStatusCode().value(),
                "요청을 처리할 수 없습니다."
            ));
    }

    // 처리되지 않은 서버 내부 오류
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(
            Exception e) {

        log.error("서버 내부 오류 발생", e);

        ErrorCode errorCode =
            ErrorCode.INTERNAL_SERVER_ERROR;

        return ResponseEntity
            .status(errorCode.getStatus())
            .body(ApiResponse.error(
                errorCode.name(),
                errorCode.getMessage()
            ));
    }
}