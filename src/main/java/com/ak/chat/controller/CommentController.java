package com.ak.chat.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.ak.chat.service.CommentService;
import com.ak.chat.dto.CommentDto;
import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    
    @Autowired
    private CommentService commentService;
    
    @PostMapping
    public CommentDto createComment(
            @RequestParam("postId") Long postId, 
            @RequestParam("authorId") Long authorId, 
            @RequestParam("text") String text, 
            @RequestParam(value = "parentCommentId", required = false) Long parentCommentId) {
        return commentService.createComment(postId, authorId, text, parentCommentId);
    }
    
    @GetMapping("/post/{postId}")
    public List<CommentDto> getCommentsByPost(
            @PathVariable("postId") Long postId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return commentService.getCommentsByPostId(postId, page, size);
    }
    
    @PostMapping("/{id}/upvote")
    public CommentDto upvote(@PathVariable("id") Long id, @RequestParam("userId") Long userId) {
        return commentService.upvoteComment(id, userId);
    }
}
