package com.ak.chat.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.ak.chat.entity.Post;
import com.ak.chat.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;

@Repository
public interface PostRepo extends JpaRepository<Post, Long> {
    @EntityGraph(attributePaths = {"author"})
    Page<Post> findByAuthorId(Long authorId, Pageable pageable);

    @EntityGraph(attributePaths = {"author"})
    Page<Post> findByAuthorIn(Collection<User> authors, Pageable pageable);

    @EntityGraph(attributePaths = {"author"})
    Page<Post> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"author"})
    Page<Post> findByRegion(String region, Pageable pageable);

    @Query("SELECT COUNT(u) FROM Post p JOIN p.upvotedBy u WHERE p.id = :postId")
    long countUpvotes(@Param("postId") Long postId);

    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM Post p JOIN p.upvotedBy u WHERE p.id = :postId AND u.id = :userId")
    boolean isUpvotedByUser(@Param("postId") Long postId, @Param("userId") Long userId);

    @Query(value = "SELECT *, (6371 * acos(cos(radians(:lat)) * cos(radians(latitude)) * cos(radians(longitude) - radians(:lng)) + sin(radians(:lat)) * sin(radians(latitude)))) AS distance FROM post WHERE latitude IS NOT NULL AND longitude IS NOT NULL ORDER BY distance ASC", 
           countQuery = "SELECT count(*) FROM post WHERE latitude IS NOT NULL AND longitude IS NOT NULL",
           nativeQuery = true)
    Page<Post> findNearestPosts(@Param("lat") Double lat, @Param("lng") Double lng, Pageable pageable);
}
