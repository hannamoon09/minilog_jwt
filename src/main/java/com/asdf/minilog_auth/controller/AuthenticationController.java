package com.asdf.minilog_auth.controller;

import com.asdf.minilog_auth.dto.AuthenticationRequestDto;
import com.asdf.minilog_auth.dto.AuthenticationResponseDto;
import com.asdf.minilog_auth.dto.UserResponseDto;
import com.asdf.minilog_auth.security.JwtUtil;
import com.asdf.minilog_auth.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v2/auth")
public class AuthenticationController {
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationController.class);

    private AuthenticationManager authenticationManager;
    private JwtUtil jwtTokenUtil;

    private UserDetailsService uSerDetailsService;
    private UserService userService;

    @Autowired // 생성자 주입으로 로그인 처리에 필요한 객체들을 받아옵니다.
    public AuthenticationController(AuthenticationManager authenticationManager, JwtUtil jwtTokenUtil, UserDetailsService uSerDetailsService, UserService userService) { // 인증 컨트롤러 생성자입니다.
        this.authenticationManager = authenticationManager; // 실제 아이디/비밀번호 인증을 맡길 객체를 저장합니다.
        this.jwtTokenUtil = jwtTokenUtil; // JWT 생성과 검증에 쓸 유틸을 저장합니다.
        this.uSerDetailsService = uSerDetailsService; // 유저 상세 정보를 불러올 서비스를 저장합니다.
        this.userService = userService; // 유저 ID 조회에 쓸 서비스를 저장합니다.
    }

    @PostMapping("/login") // 로그인 POST 요청을 처리하는 API입니다.
    public ResponseEntity<?> createAuthenticationToken( // 로그인 성공 시 JWT를 발급하는 메서드입니다.
            @RequestBody AuthenticationRequestDto authRequest // 요청 바디에서 username과 password를 받아옵니다.
    ) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequest.getUsername(),  authRequest.getPassword())) ; // 입력받은 계정 정보로 인증을 시도합니다.
            UserDetails userDetails = uSerDetailsService.loadUserByUsername(authRequest.getUsername()); // 인증된 유저의 상세 정보를 다시 불러옵니다.
            UserResponseDto userResponseDto = userService.getUserByUsername(userDetails.getUsername()); // 토큰에 넣을 유저 ID를 조회합니다.
            return ResponseEntity.ok(AuthenticationResponseDto.builder().jwt(jwtTokenUtil.generateToken(userDetails, userResponseDto.getId())).build()); // JWT를 만들어 HTTP 200 OK로 반환합니다.
        } catch (BadCredentialsException e) {
            logger.error("Authentication failed: {}", e.getMessage()); // 아이디나 비밀번호가 틀린 경우 로그를 남깁니다.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials"); // 인증 실패 시 HTTP 401을 반환합니다.
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred during authentication"); // 예상 밖의 오류는 HTTP 500으로 반환합니다.
        }

     }

}
