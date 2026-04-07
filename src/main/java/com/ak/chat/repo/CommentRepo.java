package com.ak.chat.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ak.chat.entity.Comment;

@Repository
public interface CommentRepo extends JpaRepository<Comment, Long> {
    @EntityGraph(attributePaths = {"author"})
    Page<Comment> findByPostId(Long postId, Pageable pageable);
    
    @EntityGraph(attributePaths = {"author"})
    Page<Comment> findByParentCommentId(Long parentCommentId, Pageable pageable);
    
    @EntityGraph(attributePaths = {"author"})
    Page<Comment> findByPostIdAndParentCommentIsNull(Long postId, Pageable pageable);

    @Query("SELECT COUNT(u) FROM Comment c JOIN c.upvotedBy u WHERE c.id = :commentId")
    long countUpvotes(@Param("commentId") Long commentId);

    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM Comment c JOIN c.upvotedBy u WHERE c.id = :commentId AND u.id = :userId")
    boolean isUpvotedByUser(@Param("commentId") Long commentId, @Param("userId") Long userId);
}
