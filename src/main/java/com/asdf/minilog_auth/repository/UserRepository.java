package com.asdf.minilog_auth.repository;

import com.asdf.minilog_auth.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username); // username으로 유저를 찾는 메서드입니다.
}
