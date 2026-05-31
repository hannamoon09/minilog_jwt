package com.asdf.minilog_auth.service;

import com.asdf.minilog_auth.entity.User;
import com.asdf.minilog_auth.repository.UserRepository;
import com.asdf.minilog_auth.security.MinilogGrantedAuthority;
import com.asdf.minilog_auth.security.MinilogUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MinilogUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Autowired // 생성자 주입으로 UserRepository를 받아옵니다.
    public MinilogUserDetailsService(UserRepository userRepository) { // 시큐리티 유저 조회 서비스 생성자입니다.
        this.userRepository = userRepository; // 로그인 유저 조회에 쓸 레포지토리를 저장합니다.
    }

    @Override // UserDetailsService 규격에 맞춰 구현합니다.
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException { // username으로 로그인용 유저 정보를 찾는 메서드입니다.
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username)); // username에 해당하는 유저를 DB에서 찾습니다.

        List<GrantedAuthority> authorities = user.getRoles().stream().map(MinilogGrantedAuthority::new).collect(Collectors.toList()); // 유저의 Role을 스프링 시큐리티 권한 객체로 바꿉니다.

        return new MinilogUserDetails(user.getId(), username, user.getPassword(), authorities); // 스프링 시큐리티가 쓸 UserDetails 객체를 만들어 반환합니다.
    }
}
