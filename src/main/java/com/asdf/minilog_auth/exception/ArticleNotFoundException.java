package com.asdf.minilog_auth.exception;

public class ArticleNotFoundException extends RuntimeException{
    public ArticleNotFoundException(String massage) { // 게시글을 못 찾았을 때 보여줄 메시지를 담아 예외를 만드는 생성자입니다.
        super(massage); // 부모 RuntimeException에 메시지를 넘깁니다.
    }
}
