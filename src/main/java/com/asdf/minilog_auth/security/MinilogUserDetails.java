package com.asdf.minilog_auth.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

// User 엔티티와 스프링 시큐리티 시스템 규격을 중간에서 연결해 주는 거.
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MinilogUserDetails implements UserDetails {
    // 스프링 시큐리티에서 유저를 편리하게 식별할 수 있도록 DB의 PK ID 보관.
    private Long id;

    // 시큐리티의 기본 인증 필수 항목인 계정명, 비밀번호, 권한 리스트.
    private String username;
    private String password;
    private Collection<? extends GrantedAuthority> authorities;
}