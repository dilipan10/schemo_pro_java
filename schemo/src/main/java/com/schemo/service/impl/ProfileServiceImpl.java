package com.schemo.service.impl;

import com.schemo.dto.ProfileRequest;
import com.schemo.entity.UserProfile;
import com.schemo.exception.ResourceNotFoundException;
import com.schemo.repository.UserProfileRepository;
import com.schemo.repository.UserRepository;
import com.schemo.service.ProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Upserts the demographic profile attached to a user account.
 * Normalises enums-like strings (upper case gender / social category)
 * so the eligibility engine compares consistently.
 */
@Service
public class ProfileServiceImpl implements ProfileService {

    private final UserProfileRepository profileRepository;
    private final UserRepository userRepository;

    public ProfileServiceImpl(UserProfileRepository profileRepository, UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserProfile upsert(Long userId, ProfileRequest r) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        UserProfile profile = profileRepository.findByUserId(userId).orElseGet(() -> {
            UserProfile p = new UserProfile();
            p.setUser(user);
            return p;
        });

        profile.setFullName(r.fullName());
        profile.setAge(r.age());
        profile.setGender(blankToNull(upper(r.gender())));
        profile.setState(blankToNull(r.state()));
        profile.setDistrict(blankToNull(r.district()));
        profile.setAnnualFamilyIncome(r.annualFamilyIncome());
        profile.setOccupation(blankToNull(r.occupation()));
        profile.setEducationQualification(blankToNull(r.educationQualification()));
        profile.setEmploymentStatus(blankToNull(r.employmentStatus()));
        profile.setSocialCategory(blankToNull(upper(r.socialCategory())));
        profile.setHasDisability(r.hasDisability());
        profile.setDisabilityDetails(r.hasDisability() != null && r.hasDisability()
                ? blankToNull(r.disabilityDetails()) : null);
        profile.setProfileCompletion(r.completionPercent());

        return profileRepository.save(profile);
    }

    @Override
    @Transactional
    public UserProfile getOrCreate(Long userId) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        return profileRepository.findByUserId(userId).orElseGet(() -> {
            UserProfile p = new UserProfile();
            p.setUser(user);
            p.setFullName(user.getEmail());
            p.setAge(0);
            p.setProfileCompletion(10);
            return profileRepository.save(p);
        });
    }

    private static String upper(String s) { return s == null ? null : s.trim().toUpperCase(); }

    private static String blankToNull(String s) { return (s == null || s.isBlank()) ? null : s.trim(); }
}
