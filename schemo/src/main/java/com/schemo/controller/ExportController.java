package com.schemo.controller;

import com.schemo.entity.Recommendation;
import com.schemo.entity.User;
import com.schemo.repository.RecommendationRepository;
import com.schemo.service.UserService;
import com.schemo.util.CsvExporter;
import com.schemo.util.JsonExporter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

/**
 * Module 11 — data export.
 * GET /api/export/csv  — download recommendations as CSV
 * GET /api/export/json — download recommendations as JSON
 *
 * Uses only the Java standard library + Jackson (already in classpath).
 * No extra dependencies.
 */
@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final UserService userService;
    private final RecommendationRepository recommendationRepository;

    public ExportController(UserService userService,
                            RecommendationRepository recommendationRepository) {
        this.userService = userService;
        this.recommendationRepository = recommendationRepository;
    }

    @GetMapping("/csv")
    public ResponseEntity<byte[]> csv() {
        List<Recommendation> recs = getRecsWithScheme();
        byte[] bytes = CsvExporter.toCsv(recs).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"schemo-recommendations-" + LocalDate.now() + ".csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(bytes);
    }

    @GetMapping("/json")
    public ResponseEntity<byte[]> json() {
        List<Recommendation> recs = getRecsWithScheme();
        byte[] bytes = JsonExporter.toJson(recs).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"schemo-recommendations-" + LocalDate.now() + ".json\"")
                .contentType(MediaType.APPLICATION_JSON)
                .body(bytes);
    }

    private List<Recommendation> getRecsWithScheme() {
        User user = userService.currentUser();
        if (user == null) throw new IllegalStateException("Not authenticated.");
        return recommendationRepository.findByUserIdWithScheme(user.getId());
    }
}
