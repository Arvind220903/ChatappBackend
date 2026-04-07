package com.ak.chat.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.ak.chat.service.UserService;
import com.ak.chat.entity.User;
import com.ak.chat.dto.UserDto;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/register")
    public UserDto register(@RequestBody User user) {
        return userService.registerUser(user);
    }
    
    @GetMapping("/{id}")
    public UserDto getUser(@PathVariable("id") Long id) {
        return userService.getUserById(id);
    }
    
    @GetMapping
    public List<UserDto> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/search")
    public List<UserDto> searchUsers(@RequestParam("name") String name) {
        return userService.searchUsers(name);
    }

    @PostMapping("/{id}/follow")
    public UserDto follow(@PathVariable("id") Long targetId, @RequestParam("followerId") Long followerId) {
        return userService.followUser(targetId, followerId);
    }

    @DeleteMapping("/{id}/follow")
    public UserDto unfollow(@PathVariable("id") Long targetId, @RequestParam("followerId") Long followerId) {
        return userService.unfollowUser(targetId, followerId);
    }

    @GetMapping("/{id}/followers")
    public List<UserDto> getFollowers(@PathVariable("id") Long userId) {
        return userService.getFollowers(userId);
    }

    @GetMapping("/{id}/following")
    public List<UserDto> getFollowing(@PathVariable("id") Long userId) {
        return userService.getFollowing(userId);
    }

    @PutMapping("/{id}/profile-picture")
    public UserDto updateProfilePicture(@PathVariable("id") Long userId, @RequestBody String profilePicture) {
        return userService.updateProfilePicture(userId, profilePicture);
    }
}
