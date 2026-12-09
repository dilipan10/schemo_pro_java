package com.schemo.controller;

import com.schemo.dto.ProfileRequest;
import com.schemo.dto.ProfileResponse;
import com.schemo.dto.RegisterRequest;
import com.schemo.entity.User;
import com.schemo.entity.UserProfile;
import com.schemo.exception.ResourceNotFoundException;
import com.schemo.service.ProfileService;
import com.schemo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** REST entry points for account + profile (Module 2/3 APIs). */
@RestController
@RequestMapping("/api/users")
public class UserApiController {

    private final UserService userService;
    private final ProfileService profileService;

    public UserApiController(UserService userService, ProfileService profileService) {
        this.userService = userService;
        this.profileService = profileService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        try {
            var user = userService.register(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("id", user.getId(), "email", user.getEmail(), "status", "created"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/profile")
    public ProfileResponse getProfile() {
        User user = requireUser();
        return ProfileResponse.from(profileService.getOrCreate(user.getId()));
    }

    @PutMapping("/profile")
    public ProfileResponse updateProfile(@Valid @RequestBody ProfileRequest request) {
        User user = requireUser();
        UserProfile profile = profileService.upsert(user.getId(), request);
        return ProfileResponse.from(profile);
    }

    private User requireUser() {
        User user = userService.currentUser();
        if (user == null) {
            throw new ResourceNotFoundException("Not authenticated");
        }
        return user;
    }
}

