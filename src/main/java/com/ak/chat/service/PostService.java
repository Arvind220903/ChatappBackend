package com.ak.chat.service;

import com.ak.chat.dto.PostDto;
import java.util.List;

public interface PostService {
    PostDto createPost(String title, String content, Long authorId, String region, String genre, Double latitude, Double longitude);
    PostDto getPostById(Long id, Long currentUserId);
    List<PostDto> getAllPosts(int page, int size, Long currentUserId);
    List<PostDto> getPostsByRegion(String region, int page, int size, Long currentUserId);
    List<PostDto> getPostsByUserId(Long userId, int page, int size, Long currentUserId);
    List<PostDto> getFollowingPosts(Long userId, int page, int size);
    List<PostDto> getNearestPosts(Double lat, Double lng, int page, int size, Long currentUserId);
    PostDto upvotePost(Long id, Long userId);
    void trackPostView(Long postId);
}
