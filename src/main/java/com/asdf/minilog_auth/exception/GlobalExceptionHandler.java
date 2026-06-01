package com.asdf.minilog_auth.exception;

import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ApiResponses(
            value = {
                @io.swagger.v3.oas.annotations.responses.ApiResponse(
                        responseCode = "404",
                        description = "User not found"),
                @io.swagger.v3.oas.annotations.responses.ApiResponse(
                        responseCode = "400",
                        description = "Bad request"),
                @io.swagger.v3.oas.annotations.responses.ApiResponse(
                        responseCode = "500",
                        description = "Internal server error")
            })
    @ExceptionHandler(ArticleNotFoundException.class)
    public ResponseEntity<String> handleArticleNotFoundException(
            ArticleNotFoundException ex) { // 게시글을 못 찾았을 때 처리하는 메서드입니다.
        return new ResponseEntity<>(
                ex.getMessage(), HttpStatus.NOT_FOUND); // 예외 메시지를 404 상태와 함께 반환합니다.
    }

    @ApiResponses(
            value = {
                @io.swagger.v3.oas.annotations.responses.ApiResponse(
                        responseCode = "400",
                        description = "Bad request"),
                @io.swagger.v3.oas.annotations.responses.ApiResponse(
                        responseCode = "500",
                        description = "Internal server error")
            })
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(
            IllegalArgumentException ex) { // 잘못된 요청 값이 들어왔을 때 처리하는 메서드입니다.
        return new ResponseEntity<>(
                ex.getMessage(), HttpStatus.BAD_REQUEST); // 예외 메시지를 400 상태와 함께 반환합니다.
    }

    @ApiResponses(
            value = {
                @io.swagger.v3.oas.annotations.responses.ApiResponse(
                        responseCode = "500",
                        description = "Internal server error")
            })
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex) { // 따로 처리하지 않은 예외를 처리하는 메서드입니다.
        return new ResponseEntity<>(
                ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR); // 예외 메시지를 500 상태와 함께 반환합니다.
    }

    @ApiResponses(
            value = {
                @io.swagger.v3.oas.annotations.responses.ApiResponse(
                        responseCode = "404",
                        description = "User not found"),
                @io.swagger.v3.oas.annotations.responses.ApiResponse(
                        responseCode = "500",
                        description = "Internal server error")
            })
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> handleUserNotFoundException(
            UserNotFoundException ex) { // 사용자를 못 찾았을 때 처리하는 메서드입니다.
        return new ResponseEntity<>(
                ex.getMessage(), HttpStatus.NOT_FOUND); // 예외 메시지를 404 상태와 함께 반환합니다.
    }

    @ExceptionHandler(NotAuthorizedException.class)
    public ResponseEntity<String> handleNotAuthorizedException(
            NotAuthorizedException ex) { // 권한이 없을 때 처리하는 메서드입니다.
        return new ResponseEntity<>(
                ex.getMessage(), HttpStatus.FORBIDDEN); // 예외 메시지를 403 상태와 함께 반환합니다.
    }
}
