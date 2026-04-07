package com.ak.chat.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.ak.chat.repo.PostRepo;
import com.ak.chat.repo.UserRepo;
import com.ak.chat.entity.Post;
import com.ak.chat.entity.User;
import com.ak.chat.dto.PostDto;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Async;
import java.util.List;
import java.util.LinkedList;
import java.util.Collections;
import java.util.stream.Collectors;

@Service
@Transactional
public class PostServiceImpl implements PostService {
    
    @Autowired
    private PostRepo postRepo;
    
    @Autowired
    private UserRepo userRepo;
    
    // Thread-safe list acting as LRU cache for 10 recent server-wide posts
    private final List<PostDto> recentPostsCache = Collections.synchronizedList(new LinkedList<>());
    
    @Override
    @CacheEvict(value = "posts", allEntries = true)
    public PostDto createPost(String title, String content, Long authorId, String region, String genre, Double latitude, Double longitude) {
        User author = userRepo.findById(authorId).orElseThrow(() -> new RuntimeException("User not found"));
        Post post = new Post();
        post.setTitle(title);
        post.setContent(content);
        post.setAuthor(author);
        post.setRegion(region);
        post.setGenre(genre);
        post.setLatitude(latitude);
        post.setLongitude(longitude);
        Post savedPost = postRepo.save(post);
        PostDto dto = mapToDto(savedPost, authorId);
        
        synchronized (recentPostsCache) {
            recentPostsCache.add(0, dto);
            if (recentPostsCache.size() > 10) {
                recentPostsCache.remove(recentPostsCache.size() - 1);
            }
        }
        
        return dto;
    }
    
    @Override
    @Cacheable(value = "posts", key = "#id + '-' + #currentUserId")
    public PostDto getPostById(Long id, Long currentUserId) {
        Post post = postRepo.findById(id).orElseThrow(() -> new RuntimeException("Post not found"));
        return mapToDto(post, currentUserId);
    }
    
    @Override
    @Cacheable(value = "posts", key = "'all-' + #page + '-' + #size + '-' + #currentUserId")
    public List<PostDto> getAllPosts(int page, int size, Long currentUserId) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return postRepo.findAll(pageable).getContent().stream()
                .map(p -> mapToDto(p, currentUserId))
                .collect(Collectors.toList());
    }
    
    @Override
    @Cacheable(value = "posts", key = "'region-' + #region + '-' + #page + '-' + #size + '-' + #currentUserId")
    public List<PostDto> getPostsByRegion(String region, int page, int size, Long currentUserId) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return postRepo.findByRegion(region, pageable).getContent().stream()
                .map(p -> mapToDto(p, currentUserId))
                .collect(Collectors.toList());
    }

    @Override
    public List<PostDto> getPostsByUserId(Long userId, int page, int size, Long currentUserId) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return postRepo.findByAuthorId(userId, pageable).getContent().stream()
                .map(p -> mapToDto(p, currentUserId))
                .collect(Collectors.toList());
    }

    @Override
    public List<PostDto> getFollowingPosts(Long userId, int page, int size) {
        User user = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return postRepo.findByAuthorIn(user.getFollowing(), pageable).getContent().stream()
                .map(p -> mapToDto(p, userId))
                .collect(Collectors.toList());
    }

    @Override
    public List<PostDto> getNearestPosts(Double userLat, Double userLng, int page, int size, Long currentUserId) {
        Pageable pageable = PageRequest.of(page, size); // Custom query handles order
        return postRepo.findNearestPosts(userLat, userLng, pageable).getContent().stream()
            .map(p -> {
                PostDto dto = mapToDto(p, currentUserId);
                dto.setDistance(calculateDistance(userLat, userLng, p.getLatitude(), p.getLongitude()));
                return dto;
            })
            .collect(Collectors.toList());
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth radius in km
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c; 
    }
    
    @Override
    @CacheEvict(value = "posts", allEntries = true)
    public PostDto upvotePost(Long id, Long userId) {
        Post post = postRepo.findById(id).orElseThrow(() -> new RuntimeException("Post not found"));
        User user = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        
        boolean alreadyUpvoted = postRepo.isUpvotedByUser(id, userId);
        
        if (alreadyUpvoted) {
            post.getUpvotedBy().remove(user);
        } else {
            post.getUpvotedBy().add(user);
        }
        Post savedPost = postRepo.save(post);
        return mapToDto(savedPost, userId);
    }
    
    @Override
    @Async
    public void trackPostView(Long postId) {
        // Asynchronously log or update view counts (e.g. in redis or a separate table)
        // For demonstration, we'll just log to console
        System.out.println("Async tracking view for post: " + postId + " on thread: " + Thread.currentThread().getName());
    }

    private PostDto mapToDto(Post post, Long currentUserId) {
        PostDto dto = new PostDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setAuthorName(post.getAuthor().getName());
        dto.setAuthorId(post.getAuthor().getId());
        dto.setUpvotes(post.getUpvotedBy().size()); 
        dto.setRegion(post.getRegion());
        dto.setLatitude(post.getLatitude());
        dto.setLongitude(post.getLongitude());
        dto.setGenre(post.getGenre());
        dto.setCreatedAt(post.getCreatedAt());
        dto.setAuthorProfilePicture(post.getAuthor().getProfilePicture());
        
        if (currentUserId != null) {
            dto.setUpvotedByCurrentUser(postRepo.isUpvotedByUser(post.getId(), currentUserId));
        }
        
        return dto;
    }
}
