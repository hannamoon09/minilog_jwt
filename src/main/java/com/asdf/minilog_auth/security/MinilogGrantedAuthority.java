package com.asdf.minilog_auth.security;

import com.asdf.minilog_auth.entity.Role;
import org.springframework.security.core.GrantedAuthority;

// Role Enum을 스프링 시큐리티가 이해할 수 있는 권한 규격으로 감싸주는 클래스.
public class MinilogGrantedAuthority implements GrantedAuthority {
    // 도메인 전용 Role Enum 필드.
    private final Role role;

    public MinilogGrantedAuthority(Role role) { // Role 값을 받아 권한 객체로 감싸는 생성자입니다.
        this.role = role; // 받은 Role을 필드에 저장합니다.
    }

    @Override // GrantedAuthority 규격에 맞춰 구현합니다.
    public String getAuthority() { // 스프링 시큐리티가 권한 이름을 물어볼 때 호출하는 메서드입니다.
        return role.name(); // Role enum 이름을 문자열로 반환합니다.
    }

    @Override
    public boolean equals(Object obj) { // 권한 객체끼리 같은 권한인지 비교하는 메서드입니다.
        if (this == obj) { // 자기 자신과 비교하면 바로 true입니다.
            return true; // 같은 객체라서 true를 반환합니다.
        }
        if (obj instanceof MinilogGrantedAuthority) { // 비교 대상이 같은 권한 클래스인지 확인합니다.
            return role.equals(((MinilogGrantedAuthority) obj).role); // 내부 Role 값이 같은지 비교합니다.
        }
        return false; // 타입이 다르면 다른 권한으로 봅니다.
    }

    @Override
    public int hashCode() { // 같은 권한은 같은 해시값을 갖도록 맞춰주는 메서드입니다.
        return role.hashCode(); // Role의 해시값을 그대로 사용합니다.
    }

    @Override
    public String toString() { // 로그나 디버깅에서 권한 이름이 보이도록 문자열로 바꾸는 메서드입니다.
        return this.role.name(); // Role 이름을 문자열로 반환합니다.
    }
}
