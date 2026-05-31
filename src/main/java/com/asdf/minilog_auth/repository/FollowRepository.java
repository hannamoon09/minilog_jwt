package com.asdf.minilog_auth.repository;

import com.asdf.minilog_auth.entity.Follow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FollowRepository extends JpaRepository<Follow, Long> {
    List<Follow> findByFollowerId(Long followerId); // 팔로워 ID 기준으로 팔로우 관계 목록을 찾는 메서드입니다.

    Optional<Follow> findByFollowerIdAndFolloweeId(Long followerId, Long followeeId); // 팔로워와 팔로잉 ID가 둘 다 맞는 팔로우 관계 하나를 찾는 메서드입니다.
}
