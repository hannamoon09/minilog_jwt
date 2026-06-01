package com.asdf.minilog_auth.controller;

import com.asdf.minilog_auth.dto.ArticleResponseDto;
import com.asdf.minilog_auth.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v2/feed")
public class FeedController {
    private final ArticleService articleService;

    @Autowired // 생성자 주입으로 ArticleService를 받아옵니다.
    public FeedController(ArticleService articleService) { // 피드 조회에 쓸 서비스를 세팅하는 생성자입니다.
        this.articleService = articleService; // 받아온 서비스를 필드에 저장해둡니다.
    }

    @GetMapping() // GET 요청을 처리하는 API입니다.
    @Operation(summary = "피드 조회") // Swagger 문서에 표시될 API 설명입니다.
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"), // 정상 조회 시 200 반환
        @ApiResponse(responseCode = "404", description = "사용자 없음") // 사용자를 못 찾으면 404 반환
    })
    public ResponseEntity<List<ArticleResponseDto>> getFeedList( // 팔로우 기반 피드 목록을 조회하는 메서드입니다.
            @RequestParam Long followerId // URL 파라미터에서 followerId 값을 받아옵니다.
            ) {
        List<ArticleResponseDto> feedList =
                articleService.getFeedListByFollowerId(followerId); // 서비스 계층에서 피드 목록을 조회합니다.
        return ResponseEntity.ok(feedList); // 조회 결과를 HTTP 200 OK와 함께 반환합니다.
    }
}
