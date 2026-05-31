package com.asdf.minilog_auth.exception;

public class NotAuthorizedException extends RuntimeException {
    public NotAuthorizedException(String message) { // 권한이 없을 때 보여줄 메시지를 담아 예외를 만드는 생성자입니다.
        super(message); // 부모 RuntimeException에 메시지를 넘깁니다.
    }
}
