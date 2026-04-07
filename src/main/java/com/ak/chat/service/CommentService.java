package com.ak.chat.service;

import com.ak.chat.dto.CommentDto;
import java.util.List;

public interface CommentService {
    CommentDto createComment(Long postId, Long authorId, String text, Long parentCommentId);
    List<CommentDto> getCommentsByPostId(Long postId, int page, int size);
    CommentDto upvoteComment(Long id, Long userId);
}
