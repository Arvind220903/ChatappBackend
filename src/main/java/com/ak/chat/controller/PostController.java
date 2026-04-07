package com.ak.chat.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.ak.chat.service.PostService;
import com.ak.chat.dto.PostDto;
import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    
    @Autowired
    private PostService postService;
    
    @PostMapping
    public PostDto createPost(
            @RequestParam("title") String title, 
            @RequestParam("content") String content, 
            @RequestParam("authorId") Long authorId,
            @RequestParam(value = "region", required = false) String region,
            @RequestParam(value = "genre", required = false) String genre,
            @RequestParam(value = "latitude", required = false) Double latitude,
            @RequestParam(value = "longitude", required = false) Double longitude) {
        return postService.createPost(title, content, authorId, region, genre, latitude, longitude);
    }
    
    @GetMapping("/{id}")
    public PostDto getPost(@PathVariable("id") Long id, @RequestParam(value = "userId", required = false) Long userId) {
        postService.trackPostView(id);
        return postService.getPostById(id, userId);
    }
    
    @GetMapping
    public List<PostDto> getAllPosts(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "userId", required = false) Long userId) {
        return postService.getAllPosts(page, size, userId);
    }
    
    @GetMapping("/region/{region}")
    public List<PostDto> getPostsByRegion(
            @PathVariable("region") String region,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "userId", required = false) Long userId) {
        return postService.getPostsByRegion(region, page, size, userId);
    }

    @GetMapping("/user/{userId}")
    public List<PostDto> getPostsByUser(
            @PathVariable("userId") Long userId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "currentUserId", required = false) Long currentUserId) {
        return postService.getPostsByUserId(userId, page, size, currentUserId);
    }

    @GetMapping("/following/{userId}")
    public List<PostDto> getFollowingPosts(
            @PathVariable("userId") Long userId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return postService.getFollowingPosts(userId, page, size);
    }

    @GetMapping("/nearest")
    public List<PostDto> getNearestPosts(
            @RequestParam("lat") Double lat, 
            @RequestParam("lng") Double lng,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "userId", required = false) Long userId) {
        return postService.getNearestPosts(lat, lng, page, size, userId);
    }
    
    @PostMapping("/{id}/upvote")
    public PostDto upvote(@PathVariable("id") Long id, @RequestParam("userId") Long userId) {
        return postService.upvotePost(id, userId);
    }
}
