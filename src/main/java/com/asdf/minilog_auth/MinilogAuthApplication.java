package com.asdf.minilog_auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class MinilogAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(MinilogAuthApplication.class, args);
    }

}
