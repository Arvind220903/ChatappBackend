package com.ak.chat.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import com.ak.chat.repo.UserRepo;
import com.ak.chat.entity.User;
import com.ak.chat.dto.UserDto;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.scheduling.annotation.Scheduled;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepo userRepo;
    
    private final Map<String, UserDto> userCache = new ConcurrentHashMap<>();

    @Override
    @CacheEvict(value = "users", allEntries = true)
    public UserDto registerUser(User user) {
        String emailKey = user.getEmail();
        
        // ConcurrentHashMap throws NPE if key is null. Safeguard against missing emails.
        if (emailKey != null && userCache.containsKey(emailKey)) {
            return userCache.get(emailKey);
        }
        
        java.util.Optional<User> existing = emailKey != null ? userRepo.findByEmail(emailKey) : java.util.Optional.empty();
        if (existing.isPresent()) {
            User existingUser = existing.get();
            UserDto existingDto = mapToDto(existingUser);
            if (existingUser.getEmail() != null) {
                userCache.put(existingUser.getEmail(), existingDto);
            }
            return existingDto;
        }
        
        User savedUser = userRepo.save(user);
        UserDto savedDto = mapToDto(savedUser);
        if (savedUser.getEmail() != null) {
            userCache.put(savedUser.getEmail(), savedDto);
        }
        return savedDto;
    }

    @Override
    @Cacheable(value = "users", key = "#id")
    public UserDto getUserById(Long id) {
        User user = userRepo.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        return mapToDto(user);
    }

    @Override
    public List<UserDto> getAllUsers() {
        return userRepo.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Scheduled(fixedRate = 3600000) // Runs every hour
    @Transactional
    public void syncUsersFromDbToCache() {
        List<User> dbUsers = userRepo.findAll();
        for (User user : dbUsers) {
            if (user.getEmail() != null) {
                userCache.putIfAbsent(user.getEmail(), mapToDto(user));
            }
        }
        System.out.println("User cache synced from DB. Total users in cache: " + userCache.size());
    }

    @Override
    @Transactional
    @CacheEvict(value = "users", allEntries = true)
    public UserDto followUser(Long targetId, Long followerId) {
        User target = userRepo.findById(targetId)
                .orElseThrow(() -> new RuntimeException("User not found: " + targetId));
        User follower = userRepo.findById(followerId)
                .orElseThrow(() -> new RuntimeException("User not found: " + followerId));
        target.getFollowers().add(follower);
        userRepo.save(target);
        return mapToDto(target);
    }

    @Override
    @Transactional
    @CacheEvict(value = "users", allEntries = true)
    public UserDto unfollowUser(Long targetId, Long followerId) {
        User target = userRepo.findById(targetId)
                .orElseThrow(() -> new RuntimeException("User not found: " + targetId));
        User follower = userRepo.findById(followerId)
                .orElseThrow(() -> new RuntimeException("User not found: " + followerId));
        target.getFollowers().remove(follower);
        userRepo.save(target);
        return mapToDto(target);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getFollowers(Long userId) {
        User user = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        return user.getFollowers().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getFollowing(Long userId) {
        User user = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        return user.getFollowing().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public List<UserDto> searchUsers(String name) {
        return userRepo.findByNameContainingIgnoreCase(name).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = "users", allEntries = true)
    public UserDto updateProfilePicture(Long userId, String profilePicture) {
        User user = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        user.setProfilePicture(profilePicture);
        userRepo.save(user);
        return mapToDto(user);
    }

    private UserDto mapToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setFollowerCount(user.getFollowers() != null ? user.getFollowers().size() : 0);
        dto.setFollowingCount(user.getFollowing() != null ? user.getFollowing().size() : 0);
        dto.setBio(user.getBio());
        dto.setProfilePicture(user.getProfilePicture());
        return dto;
    }
}
