package com.asdf.minilog_auth.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class User {

    private static PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles",joinColumns = @JoinColumn
            (name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Set<Role> roles;

    @OneToMany(
            mappedBy = "author",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<Article> articles;

    public static UserBuilder builder() { // User 객체를 편하게 만들 수 있도록 빌더를 시작하는 메서드입니다.
        return new UserBuilder(); // 새 UserBuilder 객체를 반환합니다.
    }

    public void setPasswordEncoder(String password) { // 받은 비밀번호를 BCrypt로 암호화해서 넣는 메서드입니다.
        this.password = passwordEncoder.encode(password); // 평문 비밀번호를 암호화한 뒤 password 필드에 저장합니다.
    }

    public static class UserBuilder {
        private Long id;
        private String username;
        private String password;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private List<Article> articles;
        private static  PasswordEncoder passwordEncoder = User.passwordEncoder;
        private Set<Role> roles;

        public UserBuilder id(Long id) { // 빌더에 유저 ID 값을 넣는 메서드입니다.
            this.id = id; // 받은 ID를 빌더 필드에 저장합니다.
            return this; // 메서드 체이닝을 위해 자기 자신을 반환합니다.
        }

        public UserBuilder username(String username) { // 빌더에 username 값을 넣는 메서드입니다.
            this.username = username; // 받은 username을 빌더 필드에 저장합니다.
            return this; // 이어서 다른 빌더 메서드를 부를 수 있게 반환합니다.
        }

        public UserBuilder password(String password) { // 빌더에 비밀번호를 넣는 메서드입니다.
            this.password = passwordEncoder.encode(password); // 받은 비밀번호를 암호화해서 저장합니다.
            return this; // 메서드 체이닝을 위해 자기 자신을 반환합니다.
        }

        public UserBuilder createdAt(LocalDateTime createdAt) { // 빌더에 생성 시간을 넣는 메서드입니다.
            this.createdAt = createdAt; // 받은 생성 시간을 빌더 필드에 저장합니다.
            return this; // 이어서 다른 값을 넣을 수 있게 반환합니다.
        }

        public UserBuilder updatedAt(LocalDateTime updatedAt) { // 빌더에 수정 시간을 넣는 메서드입니다.
            this.updatedAt = updatedAt; // 받은 수정 시간을 빌더 필드에 저장합니다.
            return this; // 이어서 다른 값을 넣을 수 있게 반환합니다.
        }

        public UserBuilder articles(List<Article> articles) { // 빌더에 작성 게시글 목록을 넣는 메서드입니다.
            this.articles = articles; // 받은 게시글 목록을 빌더 필드에 저장합니다.
            return this; // 메서드 체이닝을 위해 자기 자신을 반환합니다.
        }

        public UserBuilder roles(Set<Role> roles) { // 빌더에 유저 권한 목록을 넣는 메서드입니다.
            this.roles = roles; // 받은 권한 목록을 빌더 필드에 저장합니다.
            return this; // 이어서 다른 값을 넣을 수 있게 반환합니다.
        }

        public User build(){ // 빌더에 모아둔 값들로 실제 User 객체를 만드는 메서드입니다.
            User user = new User(); // 비어 있는 User 객체를 하나 만듭니다.
            user.id = this.id; // 빌더에 저장된 ID를 User에 넣습니다.
            user.username = this.username; // 빌더에 저장된 username을 User에 넣습니다.
            user.password = this.password; // 빌더에 저장된 password를 User에 넣습니다.
            user.createdAt = this.createdAt; // 빌더에 저장된 생성 시간을 User에 넣습니다.
            user.updatedAt = this.updatedAt; // 빌더에 저장된 수정 시간을 User에 넣습니다.
            user.articles = this.articles; // 빌더에 저장된 게시글 목록을 User에 넣습니다.
            user.roles = this.roles; // 빌더에 저장된 권한 목록을 User에 넣습니다.
            return user; // 완성된 User 객체를 반환합니다.
        }
    }
}
