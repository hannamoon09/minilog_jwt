package com.asdf.minilog_auth.service;

import com.asdf.minilog_auth.dto.ArticleResponseDto;
import com.asdf.minilog_auth.entity.Article;
import com.asdf.minilog_auth.entity.User;
import com.asdf.minilog_auth.exception.ArticleNotFoundException;
import com.asdf.minilog_auth.exception.NotAuthorizedException;
import com.asdf.minilog_auth.exception.UserNotFoundException;
import com.asdf.minilog_auth.repository.ArticleRepository;
import com.asdf.minilog_auth.repository.UserRepository;
import com.asdf.minilog_auth.util.EntityDtoMapper;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(isolation = Isolation.REPEATABLE_READ)
public class ArticleService {
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;

    @Autowired // 생성자 주입으로 필요한 레포지토리들을 받아옵니다.
    public ArticleService(
            ArticleRepository articleRepository,
            UserRepository userRepository) { // ArticleService 생성자입니다.
        this.articleRepository = articleRepository; // 게시글 DB 작업을 맡길 레포지토리를 저장합니다.
        this.userRepository = userRepository; // 유저 DB 작업을 맡길 레포지토리를 저장합니다.
    }

    public ArticleResponseDto createArticle(String content, Long userId) { // 새 게시글을 만드는 메서드입니다.
        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(
                                () ->
                                        new UserNotFoundException(
                                                String.format(
                                                        "해당 아이디(%d)를 가진 사용자를 찾을 수 없습니다.",
                                                        userId))); // 작성자 ID로 유저를 찾습니다.

        Article article =
                Article.builder()
                        .content(content)
                        .author(user)
                        .build(); // 글 내용과 작성자를 담아서 Article 엔티티를 만듭니다.
        Article savedArticle = articleRepository.save(article); // 새 게시글을 DB에 저장합니다.
        return EntityDtoMapper.toDto(savedArticle); // 저장된 게시글을 응답 DTO로 바꿔 반환합니다.
    }

    public void deleteArticle(Long authorId, Long articleId) { // 게시글을 삭제하는 메서드입니다.
        Article article =
                articleRepository
                        .findById(articleId)
                        .orElseThrow(
                                () ->
                                        new ArticleNotFoundException(
                                                String.format(
                                                        "해당 아이디(%d)를 가진 게시글을 찾을 수 없습니다.",
                                                        articleId))); // 삭제할 게시글을 먼저 찾습니다.

        if (!article.getAuthor().getId().equals(authorId)) { // 작성자 본인인지 확인합니다.
            throw new NotAuthorizedException("게시글은 작성자만 삭제할 수 있습니다."); // 작성자가 아니면 예외를 던집니다.
        }

        articleRepository.deleteById(article.getId()); // 찾은 게시글의 ID로 삭제합니다.
    }

    public ArticleResponseDto updateArticle(
            Long authorId, Long articleId, String content) { // 게시글 내용을 수정하는 메서드입니다.
        Article article =
                articleRepository
                        .findById(articleId)
                        .orElseThrow(
                                () ->
                                        new ArticleNotFoundException(
                                                String.format(
                                                        "해당 아이디(%d)를 가진 게시글을 찾을 수 없습니다.",
                                                        articleId))); // 수정할 게시글을 찾습니다.

        if (!article.getAuthor().getId().equals(authorId)) { // 작성자 본인인지 확인합니다.
            throw new NotAuthorizedException("게시글은 작성자만 수정할 수 있습니다."); // 작성자가 아니면 예외를 던집니다.
        }

        article.setContent(content); // 게시글 내용을 새 내용으로 바꿉니다.
        Article updatedArticle = articleRepository.save(article); // 수정된 게시글을 DB에 저장합니다.

        return EntityDtoMapper.toDto(updatedArticle); // 수정된 게시글을 응답 DTO로 바꿔 반환합니다.
    }

    @Transactional(readOnly = true) // 조회만 하는 작업이라 읽기 전용 트랜잭션으로 둡니다.
    public ArticleResponseDto getArticleById(Long articleId) { // 게시글 하나를 조회하는 메서드입니다.
        Article article =
                articleRepository
                        .findById(articleId)
                        .orElseThrow(
                                () ->
                                        new ArticleNotFoundException(
                                                String.format(
                                                        "해당 아이디(%d)를 가진 게시글을 찾을 수 없습니다.",
                                                        articleId))); // articleId로 게시글을 찾습니다.
        return EntityDtoMapper.toDto(article); // 찾은 게시글을 응답 DTO로 바꿔 반환합니다.
    }

    @Transactional(readOnly = true)
    public List<ArticleResponseDto> getFeedListByFollowerId(
            Long userId) { // 팔로우 기반 피드 목록을 조회하는 메서드입니다.
        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(
                                () ->
                                        new UserNotFoundException(
                                                String.format(
                                                        "해당 아이디(%d)를 가진 사용자를 찾을 수 없습니다.",
                                                        userId))); // 피드를 볼 유저가 실제로 있는지 확인합니다.

        var feedList =
                articleRepository.findAllByFollowerId(user.getId()); // 팔로우 중인 유저들의 게시글을 가져옵니다.
        return feedList.stream().map(EntityDtoMapper::toDto).toList(); // 게시글 목록을 DTO 목록으로 바꿔 반환합니다.
    }

    @Transactional(readOnly = true)
    public List<ArticleResponseDto> getArticleListByUserId(
            Long userId) { // 특정 유저의 게시글 목록을 조회하는 메서드입니다.
        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(
                                () ->
                                        new UserNotFoundException(
                                                String.format(
                                                        "해당 아이디(%d)를 가진 사용자를 찾을 수 없습니다.",
                                                        userId))); // 작성자 유저를 먼저 찾습니다.

        var articleList =
                articleRepository.findAllByAuthorId(user.getId()); // 작성자 ID로 게시글 목록을 가져옵니다.
        return articleList.stream()
                .map(EntityDtoMapper::toDto)
                .toList(); // 게시글 목록을 DTO 목록으로 바꿔 반환합니다.
    }
}
