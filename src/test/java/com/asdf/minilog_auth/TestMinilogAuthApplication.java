package com.asdf.minilog_auth;

import org.springframework.boot.SpringApplication;

public class TestMinilogAuthApplication {

    public static void main(String[] args) {
        SpringApplication.from(MinilogAuthApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
