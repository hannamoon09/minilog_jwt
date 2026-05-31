package com.asdf.minilog_auth.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override // AuthenticationEntryPoint 규격에 맞춰 구현합니다.
    public void commence( // 인증 안 된 요청이 들어왔을 때 401 응답을 만드는 메서드입니다.
            jakarta.servlet.http.HttpServletRequest request, // 들어온 HTTP 요청입니다.
            jakarta.servlet.http.HttpServletResponse response, // 직접 상태 코드와 바디를 채워 넣을 응답 객체입니다.
            AuthenticationException authenticationException // 인증 실패 원인이 담긴 예외입니다.
    )
        throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // HTTP 상태 코드를 401 Unauthorized로 지정합니다.
        response.setContentType("application/json"); // 응답 바디 형식을 JSON으로 지정합니다.

        Map<String, String> responseBody = new HashMap<>(); // 응답에 담을 메시지 맵을 만듭니다.
        responseBody.put("message", "Unauthorized"); // 인증 실패 메시지를 넣습니다.

        ObjectMapper objectMapper = new ObjectMapper(); // Map을 JSON 문자열로 바꿀 객체를 만듭니다.
        String jsonResponse = objectMapper.writeValueAsString(responseBody); // 응답 메시지를 JSON 문자열로 변환합니다.

        response.getWriter().write(jsonResponse); // 변환된 JSON을 응답 바디에 씁니다.
    }
}
