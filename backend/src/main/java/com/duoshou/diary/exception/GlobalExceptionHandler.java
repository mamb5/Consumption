package com.duoshou.diary.exception;

import com.duoshou.diary.common.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ApiResponse<Void> handleApi(ApiException ex) {
        if (ex.getCode() == 401) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.UNAUTHORIZED, ex.getMessage());
        }
        if (ex.getCode() == 403) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN, ex.getMessage());
        }
        return ApiResponse.error(ex.getCode(), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleValid(MethodArgumentNotValidException ex) {
        return ApiResponse.error(400, "参数校验失败");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleOther(Exception ex) {
        return ApiResponse.error(500, "服务器内部错误");
    }
}
