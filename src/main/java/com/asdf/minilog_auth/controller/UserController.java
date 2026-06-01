package com.asdf.minilog_auth.controller;

import com.asdf.minilog_auth.dto.UserRequestDto;
import com.asdf.minilog_auth.dto.UserResponseDto;
import com.asdf.minilog_auth.security.MinilogUserDetails;
import com.asdf.minilog_auth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v2/user")
public class UserController {
    private final UserService userService;

    @Autowired // 생성자 주입으로 UserService를 받아옵니다.
    public UserController(UserService userService) { // UserController에서 쓸 서비스를 세팅하는 생성자입니다.
        this.userService = userService; // 받아온 서비스를 필드에 저장해둡니다.
    }

    @GetMapping // GET 요청을 처리하는 API입니다.
    @Operation(summary = "사용자 목록 조회") // Swagger 문서에 표시될 API 설명입니다.
    @ApiResponses({@ApiResponse(responseCode = "200", description = "성공")}) // 정상 조회 시 200 반환
    public ResponseEntity<Iterable<UserResponseDto>> getUsers() { // 전체 사용자 목록을 조회하는 메서드입니다.
        return ResponseEntity.ok(userService.getUsers()); // 조회 결과를 HTTP 200 OK와 함께 반환합니다.
    }

    @GetMapping("/{userId}") // userId가 들어온 GET 요청을 처리합니다.
    @Operation(summary = "사용자 조회")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"),
        @ApiResponse(responseCode = "404", description = "사용자 없음")
    })
    public ResponseEntity<UserResponseDto> GetUserById( // 특정 사용자 한 명을 조회하는 메서드입니다.
            @PathVariable Long userId // URL 경로에서 userId 값을 받아옵니다.
            ) {
        Optional<UserResponseDto> user = userService.getUserById(userId); // 서비스 계층에서 사용자 정보를 조회합니다.
        return user.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build()); // 있으면 200, 없으면 404를 반환합니다.
    }

    @PostMapping // POST 요청을 처리하는 API입니다.
    @Operation(summary = "사용자 생성")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "성공")})
    public ResponseEntity<UserResponseDto> createUser( // 새 사용자를 만드는 메서드입니다.
            @RequestBody UserRequestDto user // 요청 바디에서 사용자 생성 정보를 받아옵니다.
            ) {
        UserResponseDto createdUser = userService.createUser(user); // 서비스 계층에 사용자 생성을 맡깁니다.
        return ResponseEntity.ok(createdUser); // 생성된 사용자 정보를 HTTP 200 OK와 함께 반환합니다.
    }

    @PutMapping("/{userId}") // userId가 들어온 PUT 요청을 처리합니다.
    @Operation(summary = "사용자 수정")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"),
        @ApiResponse(responseCode = "404", description = "사용자 없음")
    })
    public ResponseEntity<UserResponseDto> updateUser( // 사용자 정보를 수정하는 메서드입니다.
            @AuthenticationPrincipal MinilogUserDetails userDetails, // 현재 로그인한 사용자 정보를 받아옵니다.
            @PathVariable Long userId, // URL 경로에서 수정할 사용자 ID를 받아옵니다.
            @RequestBody UserRequestDto updatedUser // 요청 바디에서 수정할 사용자 정보를 받아옵니다.
            ) {
        UserResponseDto user =
                userService.updateUser(
                        userDetails, userId, updatedUser); // 권한 검사와 수정 처리를 서비스에 맡깁니다.
        return ResponseEntity.ok(user); // 수정 결과를 HTTP 200 OK와 함께 반환합니다.
    }

    @DeleteMapping("/{userId}") // userId가 들어온 DELETE 요청을 처리합니다.
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "사용자 삭제")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "성공"),
        @ApiResponse(responseCode = "404", description = "사용자 없음")
    })
    public ResponseEntity<Void> deleteUser( // 특정 사용자를 삭제하는 메서드입니다.
            @PathVariable Long userId // URL 경로에서 삭제할 사용자 ID를 받아옵니다.
            ) {
        userService.deleteUser(userId); // 서비스 계층에 삭제 처리를 맡깁니다.
        return ResponseEntity.noContent().build(); // 삭제 성공 시 HTTP 204 No Content를 반환합니다.
    }
}
