package com.asdf.minilog_auth.repository;

import com.asdf.minilog_auth.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    List<Article> findAllByAuthorId(Long authorId); // 작성자 ID로 해당 유저가 쓴 게시글들을 찾는 메서드입니다.

    @Query(
            "SELECT a FROM Article a JOIN a.author u JOIN Follow f" + " On u.id = f.followee.id WHERE" + " f.follower.id = :authorId ORDER BY a.createdAt DESC"
    ) // 팔로우 관계를 타고 피드에 보여줄 게시글을 가져오는 JPQL입니다.
    List<Article> findAllByFollowerId(@Param("authorId") Long authorId); // 팔로워 ID 기준으로 피드 게시글을 찾는 메서드입니다.

}
