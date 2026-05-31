package com.asdf.minilog_auth.security;

import io.jsonwebtoken.ExpiredJwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// 모든 API 요청마다 한 번씩만 거쳐 가게 스프링 시큐리티 필터 체인에 끼워 넣는 컴포넌트.
@Component
public class JwtRequestFilter extends OncePerRequestFilter {
    private static final Logger logger = LoggerFactory.getLogger(JwtRequestFilter.class);

    @Autowired
    private UserDetailsService jwtUserDetailsService; // 디비에서 유저 정보 가져올 때 사용할 서비스.

    @Autowired
    private JwtUtil jwtTokenUtil; // 토큰을 파싱하고 유효성을 검사해 주는 유틸.

    @Override // OncePerRequestFilter 규격에 맞춰 구현합니다.
    protected void doFilterInternal( // 요청마다 JWT를 확인하고 인증 정보를 세팅하는 메서드입니다.
            jakarta.servlet.http.HttpServletRequest request, // 들어온 HTTP 요청입니다.
            jakarta.servlet.http.HttpServletResponse response, // 다음 필터나 컨트롤러로 넘겨질 응답 객체입니다.
            jakarta.servlet.FilterChain filterChain // 다음 필터로 요청을 넘길 때 쓰는 체인입니다.
    ) throws jakarta.servlet.ServletException, IOException {

        String requestTokenHeader = request.getHeader("Authorization"); // HTTP 요청 헤더에서 Authorization 값을 꺼냅니다.
        String username = null; // 토큰에서 꺼낸 username을 담을 변수입니다.
        String jwt = null; // Bearer를 제거한 순수 JWT 문자열을 담을 변수입니다.

        if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) { // 토큰이 비어있지 않고 Bearer로 시작하는지 확인합니다.
            jwt = requestTokenHeader.substring(7); // Bearer 뒷부분의 진짜 토큰 문자열만 발라냅니다.
            try {
                username = jwtTokenUtil.getUsernameFromToken(jwt); // 토큰에서 유저 이름을 추출합니다.
            } catch (IllegalArgumentException e) {
                logger.error("토큰에서 유저 이름을 꺼내지 못함. 형식이 잘못된 것으로 판단됨.", e); // 토큰 형식이 이상하면 에러 로그를 남깁니다.
            } catch (ExpiredJwtException e) {
                logger.warn("유효기간이 만료된 토큰임. 다시 로그인 필요.", e); // 만료된 토큰이면 경고 로그를 남깁니다.
            }
        } else {
            logger.warn("헤더에 Bearer로 시작하는 JWT 토큰이 없음."); // 토큰이 없거나 형식이 다르면 경고 로그를 남깁니다.
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) { // username이 있고 아직 인증이 없으면 검증을 시작합니다.
            UserDetails userDetails = this.jwtUserDetailsService.loadUserByUsername(username); // DB에서 해당 유저의 비밀번호와 권한 정보를 조회합니다.

            if (jwtTokenUtil.validateToken(jwt, userDetails)) { // 유저 정보와 토큰을 비교해서 유효한지 확인합니다.
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()); // 토큰이 맞으면 인증 객체를 새로 만듭니다.

                usernamePasswordAuthenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request)); // 요청 IP나 세션 같은 웹 정보를 인증 객체에 붙입니다.

                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken); // 인증 객체를 시큐리티 컨텍스트에 저장합니다.
            } else {
                logger.warn("토큰 검증에 실패함. 유효하지 않은 토큰."); // 토큰 검증에 실패하면 경고 로그를 남깁니다.
            }
        }

        filterChain.doFilter(request, response); // 다음 필터나 컨트롤러로 요청을 넘깁니다.
    }
}
