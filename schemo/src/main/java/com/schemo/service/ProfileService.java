package com.schemo.service;

import com.schemo.dto.ProfileRequest;
import com.schemo.entity.UserProfile;

/** Profile business logic: read, upsert, completion tracking. */
public interface ProfileService {

    UserProfile upsert(Long userId, ProfileRequest request);

    UserProfile getOrCreate(Long userId);
}
