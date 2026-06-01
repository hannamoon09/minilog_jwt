package com.asdf.minilog_auth.service;

import com.asdf.minilog_auth.dto.UserRequestDto;
import com.asdf.minilog_auth.dto.UserResponseDto;
import com.asdf.minilog_auth.entity.Role;
import com.asdf.minilog_auth.entity.User;
import com.asdf.minilog_auth.exception.NotAuthorizedException;
import com.asdf.minilog_auth.exception.UserNotFoundException;
import com.asdf.minilog_auth.repository.UserRepository;
import com.asdf.minilog_auth.security.MinilogUserDetails;
import com.asdf.minilog_auth.util.EntityDtoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;

    @Autowired // 생성자 주입으로 UserRepository를 받아옵니다.
    public UserService(UserRepository userRepository) { // UserService 생성자입니다.
        this.userRepository = userRepository; // 유저 DB 작업에 쓸 레포지토리를 저장합니다.
    }

    @Transactional(readOnly = true) // 조회만 하는 작업이라 읽기 전용으로 둡니다.
    public List<UserResponseDto> getUsers() { // 전체 사용자 목록을 조회하는 메서드입니다.
        return  userRepository.findAll().stream()
                .map(EntityDtoMapper::toDto)
                .collect(Collectors.toList()); // 모든 유저를 DTO 목록으로 바꿔 반환합니다.
    }

    @Transactional(readOnly = true)
    public Optional<UserResponseDto> getUserById(Long userId) { // 사용자 ID로 유저를 조회하는 메서드입니다.
        return  userRepository.findById(userId).map(EntityDtoMapper::toDto); // 유저가 있으면 DTO로 바꿔 Optional에 담아 반환합니다.
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUserByUsername(String username) { // username으로 유저를 조회하는 메서드입니다.
        return userRepository.findByUsername(username).map(EntityDtoMapper::toDto)
                .orElseThrow(
                        () -> new UserNotFoundException(String.format("해당 이름(%s)을 가진 사용자를 찾을 수 없습니다.", username))
                );
    }

    public UserResponseDto createUser(UserRequestDto userRequestDto) { // 새 사용자를 생성하는 메서드입니다.
        if (userRepository.findByUsername(userRequestDto.getUsername()).isPresent()) { // 같은 username이 이미 있는지 확인합니다.
            throw new IllegalArgumentException("이미 존재하는 사용자 입니다."); // 중복 가입이면 예외를 던짐니다.
        }

        HashSet<Role> roles = new HashSet<>(); // 새 유저에게 줄 권한 목록을 준비합니다.
        roles.add(Role.ROLE_AUTHOR); // 기본 권한으로 AUTHOR를 넣습니다.

        if (userRequestDto.getUsername().equals("admin")) { // username이 admin이면 관리자 권한도 추가합니다.
            roles.add(Role.ROLE_ADMIN); // ADMIN 권한을 넣습니다.
        }

        User saveUser = userRepository.save(User.builder().username(userRequestDto.getUsername()).password(userRequestDto.getPassword()).roles(roles).build()); // 유저 엔티티를 만들어 DB에 저장합니다.
        return EntityDtoMapper.toDto(saveUser); // 저장된 유저를 응답 DTO로 바꿔 반환합니다.
    }

    public UserResponseDto updateUser(MinilogUserDetails userdetails, Long userId, UserRequestDto userRequestDto) { // 사용자 정보를 수정하는 메서드입니다.
        if (!userdetails.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals(Role.ROLE_ADMIN.name())) && !userdetails.getId().equals(userId)) { // 관리자도 아니고 본인도 아니면 막습니다.
            throw new NotAuthorizedException("권한이 없습니다."); // 권한이 없으면 예외를 던집니다.
        }
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(String.format("해당 아이디(%d)를 가진 사용자를 찾을 수 없습니다.", userId))); // 수정할 유저를 찾습니다.
        user.setUsername(userRequestDto.getUsername()); // username을 새 값으로 바꿉니다.
        user.setPassword(userRequestDto.getPassword()); // password를 새 값으로 바꿉니다.

        var updatedUser = userRepository.save(user); // 수정된 유저를 DB에 저장합니다.
        return EntityDtoMapper.toDto(updatedUser); // 수정 결과를 DTO로 바꿔 반환합니다.
    }

    public void deleteUser(Long userId) { // 사용자를 삭제하는 메서드입니다.
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(String.format("해당 아이디(%d)를 가진 사용자를 찾을 수 없습니다.", userId))); // 삭제할 유저를 먼저 찾습니다.
        userRepository.deleteById(user.getId()); // 찾은 유저의 ID로 삭제합니다.
    }
}
