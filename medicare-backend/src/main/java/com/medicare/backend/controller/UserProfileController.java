package com.medicare.backend.controller;

import com.medicare.backend.dto.UserProfileDto;
import com.medicare.backend.service.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserProfileController {

    @Autowired
    private UserProfileService profileService;

    @PostMapping("/profile")
    public ResponseEntity<String> createProfile(@RequestBody UserProfileDto profileDto) {
        profileService.createProfile(profileDto);
        return ResponseEntity.ok("Profile created successfully");
    }

    @GetMapping("/profile/me")
    public ResponseEntity<UserProfileDto> getMyProfile(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(profileService.getProfileByUserId(userId));
    }

    @GetMapping("/profile/{userId}")
    public ResponseEntity<UserProfileDto> getProfile(@PathVariable("userId") Long userId) {
        return ResponseEntity.ok(profileService.getProfileByUserId(userId));
    }

    @PutMapping("/profile/me")
    public ResponseEntity<UserProfileDto> updateMyProfile(@RequestHeader("X-User-Id") Long userId, 
                                                          @RequestBody UserProfileDto profileDto) {
        return ResponseEntity.ok(profileService.updateProfile(userId, profileDto));
    }

    @PutMapping("/profile/{userId}")
    public ResponseEntity<UserProfileDto> updateProfile(@PathVariable("userId") Long userId, 
                                                       @RequestBody UserProfileDto profileDto) {
        return ResponseEntity.ok(profileService.updateProfile(userId, profileDto));
    }
}
