package com.asdf.minilog_auth.util;

import com.asdf.minilog_auth.dto.ArticleResponseDto;
import com.asdf.minilog_auth.dto.FollowResponseDto;
import com.asdf.minilog_auth.dto.UserResponseDto;
import com.asdf.minilog_auth.entity.Article;
import com.asdf.minilog_auth.entity.Follow;
import com.asdf.minilog_auth.entity.User;

public class EntityDtoMapper {
    public static ArticleResponseDto toDto(Article article) { // Article 엔티티를 ArticleResponseDto로 바꾸는 메서드입니다.
        return ArticleResponseDto
                .builder()
                .articleId(article.getId())
                .content(article.getContent())
                .authorId(article.getAuthor().getId())
                .authorName(article.getAuthor().getUsername())
                .createdAt(article.getCreatedAt())
                .build(); // 게시글 응답에 필요한 값만 골라 담아 반환합니다.
    }

    public static FollowResponseDto toDto(Follow follow) { // Follow 엔티티를 FollowResponseDto로 바꾸는 메서드입니다.
        return FollowResponseDto.builder().followerId(follow.getFollower().getId()).followeeId(follow.getFollowee().getId()).build(); // 팔로워와 팔로잉 ID만 담아 반환합니다.
    }

    public static UserResponseDto toDto(User user) { // User 엔티티를 UserResponseDto로 바꾸는 메서드입니다.
        return UserResponseDto.builder().id(user.getId()).username(user.getUsername()).build(); // 비밀번호는 빼고 id와 username만 담아 반환합니다.
    }

    public static Follow toEntity(Long followerId, Long followeeId) { // followerId와 followeeId로 Follow 엔티티를 만드는 메서드입니다.
        return Follow.builder().follower(User.builder().id(followerId).build()).followee(User.builder().id(followeeId).build()).build(); // ID만 채운 User 객체를 연결해 Follow 형태로 반환합니다.
    }
}
