package com.asdf.minilog_auth.exception;

public class UserNotFoundException extends RuntimeException{
    public UserNotFoundException(String massage) { // 사용자를 못 찾았을 때 보여줄 메시지를 담아 예외를 만드는 생성자입니다.
        super(massage); // 부모 RuntimeException에 메시지를 넘깁니다.
    }
}
