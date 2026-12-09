package com.schemo.service;

import com.schemo.entity.SavedScheme;

import java.util.List;

/** Private per-user scheme bookmarks (Module 10). */
public interface SavedSchemeService {

    SavedScheme save(Long schemeId);

    void remove(Long savedSchemeId);

    List<SavedScheme> listForCurrentUser();

    boolean isSaved(Long userId, Long schemeId);
}
