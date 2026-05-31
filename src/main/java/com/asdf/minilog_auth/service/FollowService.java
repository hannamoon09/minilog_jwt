package com.asdf.minilog_auth.service;

import com.asdf.minilog_auth.dto.FollowResponseDto;
import com.asdf.minilog_auth.entity.*;
import com.asdf.minilog_auth.exception.UserNotFoundException;
import com.asdf.minilog_auth.repository.*;
import com.asdf.minilog_auth.util.EntityDtoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FollowService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;

    @Autowired // 생성자 주입으로 필요한 레포지토리들을 받아옵니다.
    public FollowService(FollowRepository followRepository, UserRepository userRepository) { // FollowService 생성자입니다.
        this.followRepository = followRepository; // 팔로우 DB 작업을 맡길 레포지토리를 저장합니다.
        this.userRepository = userRepository; // 유저 조회에 쓸 레포지토리를 저장합니다.
    }

    public FollowResponseDto follow(Long followerId, Long followeeId) { // 팔로우 관계를 생성하는 메서드입니다.
        if (followerId.equals(followeeId)) { // 자기 자신을 팔로우하려는지 확인합니다.
            throw new IllegalArgumentException("자신을 팔로우할 수 없습니다."); // 자기 자신이면 예외를 던집니다.
        }

        User follower = userRepository.findById(followerId).orElseThrow(() -> new UserNotFoundException(String.format("팔로어 아이디(%d)를 가진 사용자를 찾을 수 없습니다.", followerId))); // 팔로우를 거는 유저를 찾습니다.
        User followee = userRepository.findById(followeeId).orElseThrow(() -> new UserNotFoundException(String.format("팔로잉 아이디(%d)를 가진 사용자를 찾을 수 없습니다.", followeeId))); // 팔로우 당하는 유저를 찾습니다.

        Follow follow = followRepository.save(EntityDtoMapper.toEntity(follower.getId(),followee.getId())); // 팔로우 엔티티를 만들어 DB에 저장합니다.
        return EntityDtoMapper.toDto(follow); // 저장된 팔로우 관계를 응답 DTO로 바꿔 반환합니다.
    }

    public void unfollow(Long followerId, Long followeeId) { // 팔로우 관계를 삭제하는 메서드입니다.
        Optional<Follow> follow = Optional.ofNullable(followRepository.findByFollowerIdAndFolloweeId(followerId,followeeId).orElseThrow(() -> new UserNotFoundException(String.format("팔로어(%d)와 팔로잉(%d)을 연결하는 Follow를 찾을 " + "수 없습니다.")))); // 두 유저 사이의 팔로우 관계를 찾습니다.
        followRepository.delete(follow.get()); // 찾은 팔로우 관계를 삭제합니다.
    }

    @Transactional(readOnly = true)
    public List<FollowResponseDto> getFollowList(Long userId) { // 특정 유저의 팔로잉 목록을 조회하는 메서드입니다.
        if (userRepository.findById(userId).isEmpty()) { // 조회 대상 유저가 실제로 있는지 확인합니다.
            throw new UserNotFoundException(String.format("해당 아이디(%d)를 가진 사용자를 찾을 수 없습니다.", userId)); // 유저가 없으면 예외를 던집니다.
        }
        return followRepository.findByFollowerId(userId).stream().map(EntityDtoMapper::toDto).toList(); // 팔로우 목록을 DTO 목록으로 바꿔 반환합니다.
    }
}
