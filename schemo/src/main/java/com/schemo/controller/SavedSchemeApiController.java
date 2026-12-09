package com.schemo.controller;

import com.schemo.entity.SavedScheme;
import com.schemo.service.SavedSchemeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Saved scheme bookmarks (Module 10 endpoints). */
@RestController
@RequestMapping("/api/saved-schemes")
public class SavedSchemeApiController {

    private final SavedSchemeService savedSchemeService;

    public SavedSchemeApiController(SavedSchemeService savedSchemeService) {
        this.savedSchemeService = savedSchemeService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> save(@RequestBody Map<String, Long> body) {
        Long schemeId = body.get("schemeId");
        if (schemeId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "schemeId is required"));
        }
        SavedScheme saved = savedSchemeService.save(schemeId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("id", saved.getId(), "schemeId", schemeId, "status", "saved"));
    }

    @GetMapping
    public List<Map<String, Object>> list() {
        return savedSchemeService.listForCurrentUser().stream()
                .map(s -> Map.<String, Object>of(
                        "id", s.getId(),
                        "schemeId", s.getScheme().getId(),
                        "schemeName", s.getScheme().getName(),
                        "category", s.getScheme().getCategory(),
                        "savedAt", s.getSavedAt().toString()))
                .toList();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable Long id) {
        savedSchemeService.remove(id);
        return ResponseEntity.noContent().build();
    }
}
