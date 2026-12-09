package com.schemo.service.impl;

import com.schemo.dto.RegisterRequest;
import com.schemo.entity.Role;
import com.schemo.entity.User;
import com.schemo.entity.UserProfile;
import com.schemo.repository.UserProfileRepository;
import com.schemo.repository.UserRepository;
import com.schemo.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registration and account lookup. Passwords are only ever persisted
 * as BCrypt hashes; the raw value never leaves this method.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           UserProfileRepository profileRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User register(RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalStateException("Passwords do not match.");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalStateException("An account already exists for this email.");
        }

        User user = new User();
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user = userRepository.save(user);

        // Empty profile shell; onboarding (Phase 5) fills it in.
        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setFullName(request.fullName());
        profile.setAge(0);
        profile.setProfileCompletion(10);
        profileRepository.save(profile);

        return user;
    }

    @Override
    public User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        return userRepository.findByEmail(auth.getName()).orElse(null);
    }

    @Override
    public UserProfile profileOf(User user) {
        return profileRepository.findByUserId(user.getId()).orElseGet(() -> {
            UserProfile profile = new UserProfile();
            profile.setUser(user);
            profile.setFullName(user.getEmail());
            profile.setAge(0);
            profile.setProfileCompletion(0);
            return profileRepository.save(profile);
        });
    }
}
