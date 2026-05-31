package com.asdf.minilog_auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.io.Serial;
import java.io.Serializable;
import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

// 토큰을 생성하고 쪼개고 비밀키로 서명을 검증하는 클래스.
@Component
public class JwtUtil implements Serializable {

    // 토큰 유효 시간 5시간으로 설정.
    public static final long JWT_VALIDITY = 5 * 60 * 60;
    @Serial
    private static final long serialVersionUID = 2257226617939820384L;

    // 환경 설정 파일에 숨겨둔 비밀키 로드.
    @Value("${jwt.secret}")
    private String secret;

    public String getUsernameFromToken(String token) { // 토큰 알맹이에서 유저 이름을 꺼내오는 메서드입니다.
        return getClaimFromToken(token, Claims::getSubject); // subject에 들어있는 username을 반환합니다.
    }

    public Long getUserIdFromToken(String token) { // 토큰 안에 넣어둔 유저 DB ID를 가져오는 메서드입니다.
        String jwt; // 실제 JWT 문자열만 담을 변수입니다.
        if (token.startsWith(("Bearer "))) { // Authorization 헤더 형식으로 들어왔는지 확인합니다.
            jwt = token.substring(7); // Bearer 뒤의 진짜 토큰 부분만 잘라냅니다.
        } else {
            jwt = token; // 이미 순수 토큰이면 그대로 사용합니다.
        }
        return getClaimFromToken(jwt, claims -> claims.get("userId", Long.class)); // userId 클레임을 Long으로 꺼냅니다.
    }

    public Date getExpirationDateFromToken(String token) { // 토큰 만료 시간을 확인하는 메서드입니다.
        return getClaimFromToken(token, Claims::getExpiration); // expiration 클레임을 Date로 반환합니다.
    }

    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) { // 토큰에서 원하는 클레임만 골라 꺼내는 메서드입니다.
        Claims claims = getAllClaimsFromToken(token); // 우선 토큰을 싹 해독해서 클레임 전체를 가져옵니다.
        return claimsResolver.apply(claims); // 원하는 데이터만 뽑아서 반환합니다.
    }

    private Claims getAllClaimsFromToken(String token) { // 비밀키로 토큰 서명을 검증하고 내부 데이터를 여는 메서드입니다.
        Key signingKey = new SecretKeySpec(Base64.getDecoder().decode(secret), SignatureAlgorithm.HS256.getJcaName()); // Base64 비밀키를 JWT 서명 검증용 키로 바꿉니다.
        return Jwts.parserBuilder().setSigningKey(signingKey).build().parseClaimsJws(token).getBody(); // 토큰을 파싱해서 클레임 본문을 반환합니다.
    }

    private Boolean isTokenExpired(String token) { // 토큰이 만료됐는지 확인하는 메서드입니다.
        Date expiration = getExpirationDateFromToken(token); // 토큰에서 만료 시간을 꺼냅니다.
        return expiration.before(new Date()); // 만료 시간이 현재보다 이전인지 확인합니댜.
    }

    public String generateToken(UserDetails userDetails, Long userId) { // 로그인 성공 후 유저에게 줄 JWT를 발행하는 메서드입니다.
        Map<String, Object> claims = new HashMap<>(); // 토큰에 추가로 넣을 데이터를 담을 맵입니다.
        claims.put("userId", userId); // 나중에 쓰기 편하게 유저 식별 ID를 커스텀 데이터로 심어둡니다.

        return Jwts.builder().setClaims(claims).setSubject(userDetails.getUsername()).setIssuedAt(new Date(System.currentTimeMillis())).setExpiration(new Date(System.currentTimeMillis() + JWT_VALIDITY * 1000)).signWith(new SecretKeySpec(Base64.getDecoder().decode(secret), SignatureAlgorithm.HS256.getJcaName())).compact(); // username, 발급 시간, 만료 시간, 서명을 넣어 토큰 문자열을 만듭니다.
    }

    public Boolean validateToken(String token, UserDetails userDetails) { // 토큰이 현재 유저에게 유효한지 검증하는 메서드입니다.
        String username = getUsernameFromToken(token); // 토큰에서 username을 꺼냅니다.
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token)); // username이 같고 만료되지 않았으면 true를 반환합니다.
    }
}
