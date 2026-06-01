package com.asdf.minilog_auth.controller;

import com.asdf.minilog_auth.dto.FollowRequestDto;
import com.asdf.minilog_auth.dto.FollowResponseDto;
import com.asdf.minilog_auth.security.MinilogUserDetails;
import com.asdf.minilog_auth.service.FollowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v2/follow")
public class FollowController {
    private final FollowService followService;

    @Autowired // 생성자 주입으로 FollowService를 받아옵니다.
    public FollowController(FollowService followService) { // 팔로우 관련 요청에서 쓸 서비스를 세팅하는 생성자입니다.
        this.followService = followService; // 받아온 서비스를 필드에 저장해둡니다.
    }

    @PostMapping // POST 요청을 처리하는 API입니다.
    @Operation(summary = "팔로우") // Swagger 문서에 표시될 API 설명입니다.
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"), // 정상 팔로우 시 200 반환
        @ApiResponse(responseCode = "404", description = "사용자 없음") // 사용자를 못 찾으면 404 반환
    })
    public ResponseEntity<FollowResponseDto> follow( // 팔로우 요청을 처리하는 메서드입니다.
            @AuthenticationPrincipal MinilogUserDetails userDetails, // 현재 로그인한 사용자 정보를 받아옵니다.
            @RequestBody FollowRequestDto request // 요청 바디에서 팔로잉 ID를 받아옵니다.
            ) {
        Long followerId = userDetails.getId(); // JWT에서 인증된 사용자 ID를 팔로워로 사용합니다.
        Long followeeId = request.getFolloweeId(); // 팔로우 당하는 사람의 ID를 꺼내옵니다.
        FollowResponseDto follow =
                followService.follow(followerId, followeeId); // 서비스 계층에 팔로우 생성을 맡깁니다.
        return ResponseEntity.ok(follow); // 팔로우 결과를 HTTP 200 OK와 함께 반환합니다.
    }

    @DeleteMapping("/{followeeId}") // DELETE 요청을 처리하는 API입니다.
    @Operation(summary = "언팔로우")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"),
        @ApiResponse(responseCode = "404", description = "사용자 없음")
    })
    public ResponseEntity<Void> unfollow( // 팔로우 관계를 끊는 메서드입니다.
            @AuthenticationPrincipal MinilogUserDetails userDetails, // 현재 로그인한 사용자 정보를 받아옵니다.
            @PathVariable Long followeeId // URL 경로에서 팔로잉 ID를 받아옵니다.
            ) {
        followService.unfollow(userDetails.getId(), followeeId); // 서비스 계층에 언팔로우 처리를 맡깁니다.
        return ResponseEntity.ok().build(); // 성공하면 HTTP 200 OK를 빈 바디로 반환합니다.
    }

    @GetMapping("/{followerId}") // followerId가 들어온 GET 요청을 처리합니다.
    @Operation(summary = "팔로잉 목록 조회")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"),
        @ApiResponse(responseCode = "404", description = "사용자 없음")
    })
    public ResponseEntity<List<FollowResponseDto>> getFollowList( // 팔로잉 목록을 조회하는 메서드입니다.
            @PathVariable Long followerId // URL 경로에서 followerId 값을 받아옵니다.
            ) {
        List<FollowResponseDto> follows =
                followService.getFollowList(followerId); // 서비스 계층에서 팔로잉 목록을 조회합니다.
        return ResponseEntity.ok(follows); // 조회 결과를 HTTP 200 OK와 함께 반환합니다.
    }
}
