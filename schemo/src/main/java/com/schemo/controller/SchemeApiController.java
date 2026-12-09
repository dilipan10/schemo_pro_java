package com.schemo.controller;

import com.schemo.dto.SchemeResponse;
import com.schemo.entity.Scheme;
import com.schemo.service.SchemeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Public scheme browsing endpoints (Module 5 / 8 APIs). */
@RestController
@RequestMapping("/api/schemes")
public class SchemeApiController {

    private final SchemeService schemeService;

    public SchemeApiController(SchemeService schemeService) {
        this.schemeService = schemeService;
    }

    @GetMapping
    public List<SchemeResponse> all(@RequestParam(required = false) String category) {
        List<Scheme> schemes = (category != null && !category.isBlank())
                ? schemeService.findByCategory(category)
                : schemeService.findAll();
        return schemes.stream().map(s -> SchemeResponse.from(s, false)).toList();
    }

    @GetMapping("/{id}")
    public SchemeResponse byId(@PathVariable Long id) {
        return SchemeResponse.from(schemeService.findById(id), true);
    }

    @GetMapping("/category/{category}")
    public List<SchemeResponse> byCategory(@PathVariable String category) {
        return schemeService.findByCategory(category).stream()
                .map(s -> SchemeResponse.from(s, true)).toList();
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<SchemeResponse> byCode(@PathVariable String code) {
        return ResponseEntity.ok(SchemeResponse.from(schemeService.findByCode(code), true));
    }
}
