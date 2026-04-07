package com.ak.chat.service;

import com.ak.chat.dto.UserDto;
import com.ak.chat.entity.User;
import java.util.List;

public interface UserService {
    UserDto registerUser(User user);
    UserDto getUserById(Long id);
    List<UserDto> getAllUsers();
    UserDto followUser(Long targetId, Long followerId);
    UserDto unfollowUser(Long targetId, Long followerId);
    List<UserDto> getFollowers(Long userId);
    List<UserDto> getFollowing(Long userId);
    List<UserDto> searchUsers(String name);
    UserDto updateProfilePicture(Long userId, String profilePicture);
}
