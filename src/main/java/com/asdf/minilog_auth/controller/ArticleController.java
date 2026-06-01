package com.asdf.minilog_auth.controller;

import com.asdf.minilog_auth.dto.ArticleRequestDto;
import com.asdf.minilog_auth.dto.ArticleResponseDto;
import com.asdf.minilog_auth.security.MinilogUserDetails;
import com.asdf.minilog_auth.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v2/article")
public class ArticleController {
    private final ArticleService articleService;

    @Autowired // 생성자 주입으로 ArticleService를 받아옵니다.
    public ArticleController(
            ArticleService articleService) { // ArticleController에서 쓸 서비스를 세팅하는 생성자입니다.
        this.articleService = articleService; // 받아온 서비스를 필드에 저장해둡니다.
    }

    @PostMapping // POST 요청을 처리하는 API입니다.
    @Operation(summary = "포스트 생성") // Swagger 문서에 표시될 API 설명입니다.
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"), // 정상 생성 시 200 반환
        @ApiResponse(responseCode = "404", description = "사용자 없음") // 작성자를 못 찾으면 404 반환
    })
    public ResponseEntity<ArticleResponseDto> createArticle( // 새 게시글 생성 요청을 처리하는 메서드입니다.
            @AuthenticationPrincipal MinilogUserDetails userDetails, // 현재 로그인한 사용자 정보를 받아옵니다.
            @RequestBody ArticleRequestDto article // 요청 바디에서 게시글 정보를 받아옵니다.
            ) {
        Long userId = userDetails.getId(); // JWT에서 인증된 사용자 ID를 작성자로 사용합니다.
        ArticleResponseDto createdArticle =
                articleService.createArticle(article.getContent(), userId); // 서비스 계층에 생성 처리를 맡깁니다.
        return ResponseEntity.ok(createdArticle); // 생성 결과를 HTTP 200 OK와 함께 반환합니다.
    }

    @GetMapping("/{articleId}") // articleId가 들어온 GET 요청을 처리합니다.
    @Operation(summary = "포스트 조회")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"), // 정상 조희 시 200 반환
        @ApiResponse(responseCode = "404", description = "포스트 없음") // 게시글이 없으면 404 반환
    })
    public ResponseEntity<ArticleResponseDto> getArticle( // 게시글 하나를 조회하는 메서드입니다.
            @PathVariable("articleId") Long articleId // URL 경로에서 articleId 값을 받아옵니다.
            ) {
        var article = articleService.getArticleById(articleId); // 서비스 계층에서 게시글을 조회합니다.
        return ResponseEntity.ok(article); // 조회 결과를 HTTP 200 OK와 함께 반환합니다.
    }

    @PutMapping("/{articleId}") // articleId가 들어온 PUT 요청을 처리합니다.
    @Operation(summary = "포스트 수정")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"),
        @ApiResponse(responseCode = "404", description = "포스트 없음")
    })
    public ResponseEntity<ArticleResponseDto> updateArticle( // 특정 게시글의 내용을 수정하는 메서드입니다.
            @AuthenticationPrincipal MinilogUserDetails userDetails, // 현재 로그인한 사용자 정보를 받아옵니다.
            @PathVariable("articleId") Long articleId, // URL 경로에서 수정할 게시글 ID를 받아옵니다.
            @RequestBody ArticleRequestDto article // 요청 바디에서 새 게시글 내용을 받아옵니다.
            ) {
        var updatedArticle =
                articleService.updateArticle(
                        userDetails.getId(),
                        articleId,
                        article.getContent()); // 서비스 계층에서 수정 처리를 합니다.
        return ResponseEntity.ok(updatedArticle); // 수정된 결과를 HTTP 200 OK와 함께 반환합니다.
    }

    @DeleteMapping("/{articleId}") // articleId가 들어온 DELETE 요청을 처리합니다.
    @Operation(summary = "포스트 삭제")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "삭제됨"),
        @ApiResponse(responseCode = "404", description = "포스트 없음")
    })
    public ResponseEntity<Void> deleteArticle( // 특정 게시글을 삭제하는 메서드입니다.
            @AuthenticationPrincipal MinilogUserDetails userDetails, // 현재 로그인한 사용자 정보를 받아옵니다.
            @PathVariable Long articleId // URL 경로에서 삭제할 게시글 ID를 받아옵니다.
            ) {
        articleService.deleteArticle(userDetails.getId(), articleId); // 서비스 계층에 삭제 처리를 맡깁니다.
        return ResponseEntity.noContent().build(); // 삭제 성공 시 HTTP 204 No Content를 반환합니다.
    }

    @GetMapping // GET 요청을 처리하는 API입니다.
    @Operation(summary = "유저의 게시글 조회") // Swagger 문서에 표시될 API 설명입니다.
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "성공"), // 정상 조회 시 200 반환
        @ApiResponse(responseCode = "404", description = "게시글 없음") // 게시글이 없을 경우 404 반환
    })
    public ResponseEntity<List<ArticleResponseDto>>
            getArticleByUserId( // 특정 유저의 게시글 목록을 조회하는 메서드입니다.
            @RequestParam("authorId") Long authorId // URL 파라미터에서 authorId 값을 받아옵니다.
                    ) {
        var articleList =
                articleService.getArticleListByUserId(authorId); // 서비스 계층에서 해당 유저의 게시글 목록을 조회합니다.
        return ResponseEntity.ok(articleList); // 조회 결과를 HTTP 200 OK와 함께 반환합니다.
    }
}
