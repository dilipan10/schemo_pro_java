package com.schemo.service;

import com.schemo.dto.RegisterRequest;
import com.schemo.entity.User;
import com.schemo.entity.UserProfile;

/**
 * Account-level business logic. Controllers stay thin and delegate here.
 */
public interface UserService {

    /** Registers a new USER account. Throws IllegalStateException on duplicates / mismatch. */
    User register(RegisterRequest request);

    /** Returns the currently authenticated user entity (or null when anonymous). */
    User currentUser();

    /** Loads or creates the profile shell for the authenticated user. */
    UserProfile profileOf(User user);
}
