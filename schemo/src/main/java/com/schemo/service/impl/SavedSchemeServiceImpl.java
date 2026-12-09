package com.schemo.service.impl;

import com.schemo.entity.SavedScheme;
import com.schemo.entity.Scheme;
import com.schemo.entity.User;
import com.schemo.exception.ResourceNotFoundException;
import com.schemo.repository.SavedSchemeRepository;
import com.schemo.repository.SchemeRepository;
import com.schemo.service.SavedSchemeService;
import com.schemo.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Users can only see and delete their own bookmarks. */
@Service
public class SavedSchemeServiceImpl implements SavedSchemeService {

    private final SavedSchemeRepository savedSchemeRepository;
    private final SchemeRepository schemeRepository;
    private final UserService userService;

    public SavedSchemeServiceImpl(SavedSchemeRepository savedSchemeRepository,
                                  SchemeRepository schemeRepository,
                                  UserService userService) {
        this.savedSchemeRepository = savedSchemeRepository;
        this.schemeRepository = schemeRepository;
        this.userService = userService;
    }

    @Override
    @Transactional
    public SavedScheme save(Long schemeId) {
        User user = requireUser();
        return savedSchemeRepository.findByUserIdAndSchemeId(user.getId(), schemeId)
                .orElseGet(() -> {
                    Scheme scheme = schemeRepository.findById(schemeId)
                            .orElseThrow(() -> new ResourceNotFoundException("Scheme not found: " + schemeId));
                    SavedScheme s = new SavedScheme();
                    s.setUser(user);
                    s.setScheme(scheme);
                    return savedSchemeRepository.save(s);
                });
    }

    @Override
    @Transactional
    public void remove(Long savedSchemeId) {
        User user = requireUser();
        SavedScheme saved = savedSchemeRepository.findById(savedSchemeId)
                .orElseThrow(() -> new ResourceNotFoundException("Saved scheme not found: " + savedSchemeId));
        if (!saved.getUser().getId().equals(user.getId())) {
            throw new IllegalStateException("You can only remove your own saved schemes.");
        }
        savedSchemeRepository.delete(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SavedScheme> listForCurrentUser() {
        return savedSchemeRepository.findByUserIdWithScheme(requireUser().getId());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isSaved(Long userId, Long schemeId) {
        return savedSchemeRepository.existsByUserIdAndSchemeId(userId, schemeId);
    }

    private User requireUser() {
        User user = userService.currentUser();
        if (user == null) throw new IllegalStateException("Not authenticated.");
        return user;
    }
}
