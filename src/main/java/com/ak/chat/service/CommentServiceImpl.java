package com.ak.chat.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import com.ak.chat.repo.CommentRepo;
import com.ak.chat.repo.PostRepo;
import com.ak.chat.repo.UserRepo;
import com.ak.chat.entity.Comment;
import com.ak.chat.entity.Post;
import com.ak.chat.entity.User;
import com.ak.chat.dto.CommentDto;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentRepo commentRepo;
    
    @Autowired
    private PostRepo postRepo;
    
    @Autowired
    private UserRepo userRepo;

    @Override
    @CacheEvict(value = "comments", allEntries = true)
    public CommentDto createComment(Long postId, Long authorId, String text, Long parentCommentId) {
        Post post = postRepo.findById(postId).orElseThrow(() -> new RuntimeException("Post not found"));
        User author = userRepo.findById(authorId).orElseThrow(() -> new RuntimeException("User not found"));
        
        Comment comment = new Comment();
        comment.setText(text);
        comment.setPost(post);
        comment.setAuthor(author);
        
        if (parentCommentId != null) {
            Comment parent = commentRepo.findById(parentCommentId).orElseThrow(() -> new RuntimeException("Parent comment not found"));
            comment.setParentComment(parent);
        }
        
        Comment savedComment = commentRepo.save(comment);
        return mapToDto(savedComment);
    }

    @Override
    @Cacheable(value = "comments", key = "#postId + '-' + #page + '-' + #size")
    public List<CommentDto> getCommentsByPostId(Long postId, int page, int size) {
        return commentRepo.findByPostId(postId, PageRequest.of(page, size, Sort.by("createdAt").descending()))
                .getContent().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @CacheEvict(value = "comments", allEntries = true)
    public CommentDto upvoteComment(Long id, Long userId) {
        Comment comment = commentRepo.findById(id).orElseThrow(() -> new RuntimeException("Comment not found"));
        User user = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        
        boolean alreadyUpvoted = commentRepo.isUpvotedByUser(id, userId);
        
        if (alreadyUpvoted) {
            comment.getUpvotedBy().remove(user);
        } else {
            comment.getUpvotedBy().add(user);
        }
        Comment savedComment = commentRepo.save(comment);
        return mapToDto(savedComment);
    }

    private CommentDto mapToDto(Comment comment) {
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setText(comment.getText());
        dto.setPostId(comment.getPost().getId());
        dto.setAuthorName(comment.getAuthor().getName());
        dto.setAuthorId(comment.getAuthor().getId());
        dto.setUpvotes(comment.getUpvotedBy().size());
        dto.setCreatedAt(comment.getCreatedAt());
        if (comment.getParentComment() != null) {
            dto.setParentCommentId(comment.getParentComment().getId());
        }
        return dto;
    }
}
